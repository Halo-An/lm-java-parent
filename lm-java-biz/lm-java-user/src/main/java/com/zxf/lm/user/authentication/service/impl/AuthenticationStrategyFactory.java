package com.zxf.lm.user.authentication.service.impl;

import com.zxf.lm.user.authentication.service.AuthenticationStrategy;
import com.zxf.lm.core.enums.ClientTypeEnum;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 认证策略工厂
 *
 * @Author: leiming
 * @CreateTime: 2026-04-01  16:52
 */
@Component
public class AuthenticationStrategyFactory {

    @Autowired
    private List<AuthenticationStrategy> strategies;

    private Map<ClientTypeEnum, AuthenticationStrategy> strategyMap;

    @PostConstruct
    public void init() {
        strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        AuthenticationStrategy::support,
                        Function.identity()
                ));
    }

    public AuthenticationStrategy getStrategy(ClientTypeEnum clientTypeEnum) {
        AuthenticationStrategy strategy = strategyMap.get(clientTypeEnum);
        if (strategy == null) {
            throw new IllegalArgumentException("不支持的端类型: " + clientTypeEnum);
        }
        return strategy;
    }
}
