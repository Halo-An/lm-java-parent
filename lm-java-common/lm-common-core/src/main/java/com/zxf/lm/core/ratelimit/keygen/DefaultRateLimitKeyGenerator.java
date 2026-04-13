package com.zxf.lm.core.ratelimit.keygen;

import com.zxf.lm.core.satoken.utils.LoginHelper;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;

/**
 * 默认限流Key生成器
 * @author dl
 * @since 2025-8-27 10:50:02
 */
@Component("defaultRateLimitKeyGenerator")
public class DefaultRateLimitKeyGenerator implements RateLimitKeyGenerator {

    @Override
    public String generatePersonalKey(Method method, Object[] args) {
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        Long enterpriseId = LoginHelper.getEnterpriseId();
        if (enterpriseId == null) {
            enterpriseId = 0L;
        }

        Long userId = LoginHelper.getUserId();
        if (userId == null) {
            userId = 0L;
        }

        return String.format("personal_org_%d_user_%d_class_%s_method_%s", enterpriseId, userId, className, methodName);
    }

    @Override
    public String generateGlobalKey(Method method, Object[] args) {
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        return String.format("global_class_%s_method_%s", className, methodName);
    }
}
