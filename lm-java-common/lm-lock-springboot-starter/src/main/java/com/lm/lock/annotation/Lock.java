package com.lm.lock.annotation;

import com.lm.lock.enums.PrefixType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 可重入锁
 * <p>
 * 进入该注解的方法之前会尝试加锁waiteTime秒，未获取到会抛出异常，获取到则持有该锁并执行方法体；
 * 过程中通过watch dog机制自动对锁有效期进行延时，从而避免因方法执行过久导致锁超时失效；
 * 方法执行完成后自动释放锁。
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Lock {

    /**
     * SpEL表达式数组，用于组成加锁key
     * 多个时会通过 ":" 连接
     */
    String[] spels() default {};

    /**
     * 加锁最长等待时间（秒），请求尝试获取锁超过该时间则放弃获取
     */
    long waiteTime() default 10L;

    /**
     * key 前缀类型，默认为类名+方法名
     */
    PrefixType prefixType() default PrefixType.CLASS_METHOD;

    /**
     * key 前缀
     * 当 prefixType 为 CUSTOM（自定义）时，该值有效
     */
    String prefix() default "";
}
