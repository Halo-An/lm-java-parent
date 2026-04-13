package com.zxf.lm.gateway.config;

import com.alibaba.nacos.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * 跨域配置
 * todo: 白名单动态配置过少，为防止每次请求都重新创建跨域过滤器，未添加@RefreshScope注解，后续如需支持动态配置请添加
 *
 * @author xjr
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsWebFilter corsWebFilter(@Value("${cors.credential-ip-list:*}") String credentialIpList) {
        final UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration configuration = new CorsConfiguration();
        if ("*".equals(credentialIpList)) {
            configuration.addAllowedOriginPattern("*");
        } else {
            String[] credentialIpArray = StringUtils.split(credentialIpList, ",");
            if (credentialIpArray.length > 0) {
                for (String ip : credentialIpArray) {
                    configuration.addAllowedOrigin(ip);
                }
            }
        }
        configuration.addAllowedHeader("*");
        configuration.addAllowedMethod("*");
        configuration.setAllowCredentials(true);
        source.registerCorsConfiguration("/**", configuration);
        return new CorsWebFilter(source);
    }
}
