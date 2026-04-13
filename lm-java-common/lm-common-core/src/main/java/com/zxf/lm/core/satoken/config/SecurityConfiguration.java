package com.zxf.lm.core.satoken.config;

import cn.dev33.satoken.filter.SaServletFilter;
import cn.dev33.satoken.same.SaSameUtil;
import cn.dev33.satoken.util.SaResult;
import com.zxf.lm.core.domain.ResponseEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.List;

/**
 * 权限安全配置
 *
 */
@Import(SaTokenConfiguration.class)
@Configuration
public class SecurityConfiguration implements WebMvcConfigurer {

    /**
     * 校验是否从网关转发
     */
    @Bean
    public SaServletFilter getSaServletFilter(@Value("${sa-token.exclude-uri:/actuator/**,/token/**," +
            "/swagger-resources/**,/webjars/**,/swagger-ui.html,/doc.html,/v3/api-docs/**,/v2/api-docs/**,/customer/**}") List<String> excludeUri) {
        return new SaServletFilter()
                .addInclude("/**")
                .setExcludeList(excludeUri)
                .setAuth(obj -> SaSameUtil.checkCurrentRequestToken())
                                .setError(e -> SaResult.error("Authentication failed").setCode(ResponseEntity.UNAUTHORIZED));
    }

}
