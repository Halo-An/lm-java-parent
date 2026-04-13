package com.zxf.lm.clue;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * @author xjr
 */
@EnableDubbo
@MapperScan("com.zxf.lm.clue.*.dao")
@SpringBootApplication(scanBasePackages = "com.zxf.lm")
@EnableAspectJAutoProxy(exposeProxy = true)
public class ClueApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClueApplication.class, args);
    }

}
