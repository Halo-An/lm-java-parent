package com.zxf.lm.core.cache.support;

import javax.annotation.Nullable;

/**
 * 缓存全局上下文
 *
 * @author xjr
 */
public class CacheGlobalContext {

    private static final ThreadLocal<RedisKeyGenerator> GLOBAL_KEY_GENERATOR_MAP = new ThreadLocal<>();

    public static void useGlobalKeyGenerator() {
        GLOBAL_KEY_GENERATOR_MAP.set(new GlobalKeyGenerator());
    }

    /***
     * 取出当前上下文的keyGenerator, 并且移除
     * @return
     */
    @Nullable
    public static RedisKeyGenerator takOut() {
        RedisKeyGenerator jedisKeyGenerator = GLOBAL_KEY_GENERATOR_MAP.get();
        GLOBAL_KEY_GENERATOR_MAP.remove();
        return jedisKeyGenerator;
    }

}
