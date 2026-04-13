package com.zxf.lm.core.ratelimit.keygen;

import com.zxf.lm.core.satoken.utils.LoginHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * 自定义限流Key生成器 - 支持SpEL表达式
 * 支持SpEL表达式，例如：
 * 'org_' + #reportParams.curOrgId + '_user_' + #reportParams.curUserId + '_class_' + #className + '_method_' + #methodName
 * 解释：reportParams 表示方法参数对象； className 表示类名； methodName 表示方法名；
 * customKey = "'org_' + #reportParams.curOrgId + '_user_' + #reportParams.curUserId + '_class_' + #className + '_method_' + #methodName";
 *
 * @author dl
 * @since 2025-8-27 10:42:53
 */
@Slf4j
@Component("customRateLimitKeyGenerator")
public class CustomRateLimitKeyGenerator implements RateLimitKeyGenerator {

    private final ExpressionParser parser = new SpelExpressionParser();

    /**
     * 根据SpEL表达式生成key
     */
    public String generateKey(String keyExpression, Method method, Object[] args) {
        try {
            EvaluationContext context = new StandardEvaluationContext();

            // 设置方法参数到上下文
            Parameter[] parameters = method.getParameters();
            for (int i = 0; i < parameters.length && i < args.length; i++) {
                context.setVariable(parameters[i].getName(), args[i]);
            }

            // 设置方法信息到上下文
            context.setVariable("className", method.getDeclaringClass().getSimpleName());
            context.setVariable("methodName", method.getName());

            Expression expression = parser.parseExpression(keyExpression);
            String key = expression.getValue(context, String.class);

            log.info("SpEL鐞涖劏鎻蹇曟晸閹存仈ey: {} -> {}", keyExpression, key);
            return key;
        } catch (Exception e) {
            log.error("SpEL鐞涖劏鎻蹇毿掗弸鎰亼鐠? {}", keyExpression, e);
            // 解析失败时使用默认策略
            return generatePersonalKey(method, args);
        }
    }

    @Override
    public String generatePersonalKey(Method method, Object[] args) {
        // 默认个人限流key生成逻辑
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
        // 默认全局限流key生成逻辑
        String className = method.getDeclaringClass().getSimpleName();
        String methodName = method.getName();
        return String.format("global_class_%s_method_%s", className, methodName);
    }
}
