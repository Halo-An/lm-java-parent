package com.zxf.lm.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Pulsar客户端配置
 *
 * @author xjr
 */
@Configuration
public class PulsarClientConfig {

    @Value("${pulsar.serverUrl}")
    private String serviceUrl;

    @Value("${pulsar.token}")
    private String token;

}
