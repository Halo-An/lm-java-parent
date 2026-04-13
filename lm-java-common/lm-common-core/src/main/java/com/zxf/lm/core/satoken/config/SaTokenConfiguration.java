package com.zxf.lm.core.satoken.config;

import com.zxf.lm.core.factory.YmlPropertySourceFactory;
import org.springframework.context.annotation.PropertySource;

/**
 * Sa-Token 配置
 */
@PropertySource(value = "classpath:satoken.yml", factory = YmlPropertySourceFactory.class)
public class SaTokenConfiguration {


}
