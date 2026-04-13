package com.zxf.lm.core.ratelimit.keygen;

import java.lang.reflect.Method;

/**
 * 限流Key生成器接口
 * @author dl
 * @since 2025-8-27 10:50:02
 */
public interface RateLimitKeyGenerator {

    /**
     * 生成个人限流key
     *
     * @param method 方法
     * @param args 参数
     * @return 限流key
     */
    String generatePersonalKey(Method method, Object[] args);

    /**
     * 生成全局限流key
     *
     * @param method 方法
     * @param args 参数
     * @return 限流key
     */
    String generateGlobalKey(Method method, Object[] args);
}
