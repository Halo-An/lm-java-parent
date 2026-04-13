package com.zxf.lm.user.aop;

import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.enums.DeviceTypeEnum;
import com.zxf.lm.core.exception.BusinessException;
import com.zxf.lm.core.satoken.utils.LoginHelper;
import com.zxf.lm.user.annotation.ClientTypeAuth;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Slf4j
@Aspect
@Component
public class ClientTypeAuthAspect {

    @Before("@annotation(clientTypeAuth)")
    public void beforeMethod(JoinPoint joinPoint, ClientTypeAuth clientTypeAuth) {
        // 当前登录用户的端类型
        ClientTypeEnum currClientType = LoginHelper.getClientType();

        // 接口允许的端类型
        ClientTypeEnum[] allowedClientType = clientTypeAuth.allowedClientType();

        if (!Arrays.asList(allowedClientType).contains(currClientType)) {
            throw new BusinessException("无权访问接口");
        }

        // 当前登录用户的设备类型
        DeviceTypeEnum currDeviceType = LoginHelper.getDeviceType();

        // 接口允许的设备类型
        DeviceTypeEnum[] allowedDeviceType = clientTypeAuth.allowedDeviceType();

        if (!Arrays.asList(allowedDeviceType).contains(currDeviceType)) {
            throw new BusinessException("无权访问接口");
        }
    }
}
