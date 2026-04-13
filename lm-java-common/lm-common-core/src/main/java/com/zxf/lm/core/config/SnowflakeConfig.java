package com.zxf.lm.core.config;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.net.NetUtil;
import cn.hutool.core.util.IdUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class SnowflakeConfig {

    @Bean
    public Snowflake snowflake() {
        String ip = NetUtil.getLocalhostStr();
        String workId = ip.substring(ip.length() - 1);
        return IdUtil.getSnowflake(Integer.parseInt(workId), 1L);
    }
}
