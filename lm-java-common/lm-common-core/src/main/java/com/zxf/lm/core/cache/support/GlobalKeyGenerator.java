package com.zxf.lm.core.cache.support;

import java.util.Collection;

/**
 * 生成全局缓存key(不区分企业)
 * <p>不区分企业的全局缓存key生成实现</p>
 *
 * @author xjr
 */
public class GlobalKeyGenerator implements RedisKeyGenerator {

    @Override
    public String generateSingleKey(String originKey) {
        return originKey;
    }

    @Override
    public Collection<String> generateMultiKey(Collection<String> originCollection) {
        return originCollection;
    }
}
