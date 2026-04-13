package com.lm.lock.aspect;

import com.lm.lock.annotation.Lock;
import com.zxf.lm.core.exception.BusinessException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.concurrent.TimeUnit;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

/**
 * @Author: leiming
 * @CreateTime: 2024-07-25  13:58
 */

@Aspect
public class LockAspect {

    @Resource
    private RedissonClient redissonClient;

    @Pointcut("@annotation(com.lm.lock.annotation.Lock)")
    public void pointCut() {
    }

    @SneakyThrows
    @Around("pointCut()")
    public Object around(ProceedingJoinPoint point) {

        //获取切点方法对象
        final Method method = ((MethodSignature) point.getSignature()).getMethod();
        //获取方法形参数组
        final Parameter[] parameters = method.getParameters();
        //获取方法实参数组
        final Object[] args = point.getArgs();

        //获取Lock注解及注解参数
        final Lock lock = method.getAnnotation(Lock.class);
        final String[] spels = lock.spels();
        final long waiteTime = lock.waiteTime();

        //装载SpEL表达式上下文
        final StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < parameters.length; i++) {
            context.setVariable(parameters[i].getName(), args[i]);
        }

        //从上下文中获取指定的参数值，以分号拼接
        String selectedParams = "";
        final ExpressionParser parser = new SpelExpressionParser();
        for (int i = 0; i < spels.length; i++) {
            selectedParams += parser.parseExpression(spels[i]).getValue(context, String.class);
            if (i != spels.length - 1) {
                selectedParams += ":";
            }
        }

        String redisKey;
        switch (lock.prefixType()) {
            case CLASS:
                redisKey = point.getTarget().getClass().getName();
                break;
            case METHOD:
                redisKey = method.getName();
                break;
            case CUSTOM:
                redisKey = lock.prefix();
                break;
            default:
                //以类名+方法名+参数值作为锁的key
                redisKey = point.getTarget().getClass().getName() + ":" + method.getName();
        }

        if (!selectedParams.isEmpty()) {
            redisKey += ":" + selectedParams;
        }

        //获取锁对象
        RLock rLock = redissonClient.getLock(redisKey);

        //尝试加锁，超时时间为waiteTime
        boolean successLock;
        try {
            successLock = rLock.tryLock(waiteTime, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        //加锁成功，执行切点方法并在方法执行完后释放锁，否则抛出异常
        if (!successLock) {
            BusinessException.fail("获取锁失败，请稍后重试");
        }
        try {
            Object obj = point.proceed();
            return obj;
        } finally {
            rLock.forceUnlock();
        }
    }
}
