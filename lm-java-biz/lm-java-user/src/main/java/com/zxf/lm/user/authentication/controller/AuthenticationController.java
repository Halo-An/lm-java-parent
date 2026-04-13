package com.zxf.lm.user.authentication.controller;

import com.zxf.lm.core.domain.ResponseEntity;
import com.zxf.lm.user.authentication.model.dto.UserLoginDTO;
import com.zxf.lm.user.authentication.service.impl.AuthenticationStrategyFactory;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录鉴权控制器
 *
 * @author xjr
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    @Resource
    private AuthenticationStrategyFactory authenticationStrategyFactory;

    @PostMapping("/doLogin/sms")
    public ResponseEntity<String> doLoginSms(@RequestBody @Validated UserLoginDTO userLoginDTO) {
        String token = authenticationStrategyFactory.getStrategy(userLoginDTO.getClientType()).authenticate(userLoginDTO);
        return ResponseEntity.ok("登录成功", token);
    }
}
