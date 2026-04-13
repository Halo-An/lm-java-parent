package com.zxf.lm.core.cache.support;

import cn.dev33.satoken.exception.NotLoginException;
import com.zxf.lm.core.satoken.utils.LoginHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * 企业缓存key生成器
 * <p>企业调用缓存服务添加缓存key默认包含企业id,以区分不同企业相同业务缓存
 *
 * @author xjr
 */
public class EnterpriseKeyGenerator implements RedisKeyGenerator {

    @Override
    public String generateSingleKey(String originKey) {
        return concatEnterpriseId(originKey);
    }

    @Override
    public Collection<String> generateMultiKey(Collection<String> originCollection) {
        List<String> generatedKeys = new ArrayList<>();
        for (String originKey : originCollection) {
            generatedKeys.add(concatEnterpriseId(originKey));
        }
        return generatedKeys;
    }

    /**
     * 企业调用缓存服务添加缓存key默认包含企业id
     *
     * @param originKey 缓存key
     * @return
     */
    private String concatEnterpriseId(String originKey) {
        Long enterpriseId;
        try {
            enterpriseId = LoginHelper.getEnterpriseId();
        } catch (NotLoginException e) {
            // 如果是异步线程调用登录信息，则从本地线程本地变量中获取企业信息
            enterpriseId = LoginHelper.getSpEnterpriseId();
        }
        if (Objects.isNull(enterpriseId)) {
            return originKey;
        }
        return enterpriseId + ":" + originKey;
    }
}
