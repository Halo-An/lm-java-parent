package com.zxf.lm.core.ratelimit.aspect;

import cn.hutool.core.util.StrUtil;
import com.zxf.lm.core.ratelimit.annotation.RateLimit;
import com.zxf.lm.core.ratelimit.exception.RateLimitException;
import com.zxf.lm.core.ratelimit.keygen.CustomRateLimitKeyGenerator;
import com.zxf.lm.core.ratelimit.keygen.RateLimitKeyGenerator;
import com.zxf.lm.core.ratelimit.service.RateLimitService;
import jakarta.annotation.Resource;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.lang.reflect.Method;

/**
 * 限流切面
 * @author dl
 * @since 2025-8-27 10:45:00
 */
@Slf4j
@Aspect
@Component
@Order(1)
public class RateLimitAspect {

    @Resource
    private RateLimitService rateLimitService;

    @Resource
    private ApplicationContext applicationContext;

    @Resource
    private CustomRateLimitKeyGenerator customKeyGenerator;

    @SneakyThrows
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        try {
            // 生成限流key
            String personalKey = generatePersonalKey(method, args, rateLimit);
            String globalKey = generateGlobalKey(method, args, rateLimit);

            // 是否开启个人限流
            boolean enablePersonal = rateLimit.enablePersonal();

            // 是否开启全局限流
            boolean enableGlobal = rateLimit.enableGlobal();

            // 原子化检查个人+全局限流
            if (enablePersonal || enableGlobal) {
                RateLimitService.DualRateLimitResult result = rateLimitService.checkDualRateLimit(
                        personalKey, globalKey, enablePersonal, rateLimit.personalRate(), rateLimit.personalWindow(),
                        enableGlobal, rateLimit.globalRate(), rateLimit.globalWindow()
                );

                if (!result.isAllowed()) {
                    String message = StrUtil.emptyToDefault(rateLimit.message(), "鐠佸潡妫舵０鎴犲芳鏉╁洭鐝敍宀冾嚞缁嬪秴鎮楅崘宥堢槸");
                    log.warn("{}闂勬劖绁︾憴锕€褰?- method: {}, personalKey: {}, globalKey: {}",
                            result.getTriggerType(), method.getName(), personalKey, globalKey);
                    throw new RateLimitException(message, result.getTriggerType());
                }
            }

            // 执行目标方法
            return joinPoint.proceed();

        } catch (RateLimitException e) {
            throw e;
        } catch (Exception e) {
            log.error("Rate limit aspect execution failed", e);
            // 异常情况下继续执行
            return joinPoint.proceed();
        }
    }

    /**
     * 生成个人限流key
     */
    private String generatePersonalKey(Method method, Object[] args, RateLimit rateLimit) {
        // 如果有自定义key表达式，使用自定义生成器
        if (StringUtils.hasText(rateLimit.customKey())) {
            return customKeyGenerator.generateKey(rateLimit.customKey(), method, args);
        }

        // 使用指定的key生成器
        try {
            RateLimitKeyGenerator keyGenerator = applicationContext.getBean(rateLimit.keyGenerator(), RateLimitKeyGenerator.class);
            return keyGenerator.generatePersonalKey(method, args);
        } catch (Exception e) {
            log.error("Rate limit aspect execution failed", e);
            // 使用默认生成器
            RateLimitKeyGenerator defaultGenerator = applicationContext.getBean(
                    "defaultRateLimitKeyGenerator", RateLimitKeyGenerator.class);
            return defaultGenerator.generatePersonalKey(method, args);
        }
    }

    /**
     * 生成全局限流key
     */
    private String generateGlobalKey(Method method, Object[] args, RateLimit rateLimit) {
        try {
            RateLimitKeyGenerator keyGenerator = applicationContext.getBean(rateLimit.keyGenerator(), RateLimitKeyGenerator.class);
            return keyGenerator.generateGlobalKey(method, args);
        } catch (Exception e) {
            log.error("Rate limit aspect execution failed", e);
            // 使用默认生成器
            RateLimitKeyGenerator defaultGenerator = applicationContext.getBean("defaultRateLimitKeyGenerator", RateLimitKeyGenerator.class);
            return defaultGenerator.generateGlobalKey(method, args);
        }
    }
}
