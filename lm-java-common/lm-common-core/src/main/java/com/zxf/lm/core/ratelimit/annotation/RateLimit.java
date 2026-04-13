package com.zxf.lm.core.ratelimit.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 限流注解
 * @author dl
 * @since 2025-8-27 10:43:44
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 限流key的生成策略
     * defaultRateLimitKeyGenerator 默认的生成策略；customRateLimitKeyGenerator 自定义的生成策略(需要配置customKey表达式);
     */
    String keyGenerator() default "defaultRateLimitKeyGenerator";

    /**
     * 自定义限流key表达式
     * 支持SpEL表达式，例如：
     * 'org_' + #reportParams.curOrgId + '_user_' + #reportParams.curUserId + '_class_' + #className + '_method_' + #methodName
     * 解释：reportParams 表示方法参数对象； className 表示类名； methodName 表示方法名；
     * customKey = "'org_' + #reportParams.curOrgId + '_user_' + #reportParams.curUserId + '_class_' + #className + '_method_' + #methodName";
     */
    String customKey() default "";

    /**
     * 是否启用个人限流
     */
    boolean enablePersonal() default true;

    /**
     * 个人限流频率（次数）
     */
    int personalRate() default 15;

    /**
     * 个人限流时间窗口（秒）
     */
    int personalWindow() default 60;

    /**
     * 是否启用全局限流
     */
    boolean enableGlobal() default true;

    /**
     * 全局限流频率（次数）
     */
    int globalRate() default 100;

    /**
     * 全局限流时间窗口（秒）
     */
    int globalWindow() default 60;

    /**
     * 限流提示信息
     */
    String message() default "鐠佸潡妫舵０鎴犲芳鏉╁洭鐝敍宀冾嚞缁嬪秴鎮楅崘宥堢槸";
}
