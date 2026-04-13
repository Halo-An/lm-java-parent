package com.zxf.lm.core.config;

import java.util.concurrent.TimeUnit;
import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: tangtj
 * @create: 2024-09-11 15:21
 **/
@Configuration
public class BusinessHttpConfig {
    @Value("${http.connect.timeout:200000}")
    private int connectTimeout;

    @Value("${http.read.timeout:200000}")
    private int readTimeout;

    @Value("${http.max.idle.connections:5}")
    private int maxIdleConnections;

    @Value("${http.keep.alive.duration:300000}")
    private long keepAliveDuration;

    @Bean
    public OkHttpClient okHttpClient() {
        return new OkHttpClient.Builder()
                .connectionPool(pool())
                .connectTimeout(connectTimeout, TimeUnit.MILLISECONDS)
                .readTimeout(readTimeout, TimeUnit.MILLISECONDS)
                .build();
    }

    @Bean
    public ConnectionPool pool() {
        return new ConnectionPool(maxIdleConnections, keepAliveDuration, TimeUnit.MILLISECONDS);
    }
}
