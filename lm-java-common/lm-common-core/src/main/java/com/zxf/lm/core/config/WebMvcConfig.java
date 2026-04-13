package com.zxf.lm.core.config;

import com.zxf.lm.core.interceptor.WebLogMdcHandlerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @Author: leiming
 * @CreateTime: 2024-07-24  11:01
 */
@Configuration
@EnableWebMvc
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // MDC
        WebLogMdcHandlerInterceptor mdcInterceptor = new WebLogMdcHandlerInterceptor();
        registry.addInterceptor(mdcInterceptor);
    }
}
