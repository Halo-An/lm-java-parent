package com.zxf.lm.finance;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author xjr
 */
@EnableDubbo
@MapperScan("com.zxf.lm.finance.*.dao")
@SpringBootApplication(scanBasePackages = "com.zxf.lm")
@EnableAspectJAutoProxy(exposeProxy = true)
public class FinanceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceApplication.class, args);
    }

}
