package com.zxf.lm.core.cache.support;

import java.util.Collection;

/**
 * 缓存key生成器接口
 *
 * @author xjr
 */
public interface RedisKeyGenerator {

    /**
     * 生成单key
     *
     * @param originKey 缓存key值
     * @return
     */
    String generateSingleKey(String originKey);

    /**
     * 批量生成key
     *
     * @param originCollection  缓存key集合
     * @return
     */
    Collection<String> generateMultiKey(Collection<String> originCollection);
}
