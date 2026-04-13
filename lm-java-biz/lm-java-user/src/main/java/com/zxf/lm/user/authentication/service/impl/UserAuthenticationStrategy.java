package com.zxf.lm.user.authentication.service.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.satoken.model.UserLoginUser;
import com.zxf.lm.user.authentication.model.dto.UserLoginDTO;
import com.zxf.lm.user.authentication.service.AuthenticationStrategy;
import org.springframework.stereotype.Component;

/**
 * 用户端认证策略
 *
 * @Author: leiming
 * @CreateTime: 2026-04-01  16:54
 */
@Component
public class UserAuthenticationStrategy implements AuthenticationStrategy {

    @Override
    public ClientTypeEnum support() {
        return ClientTypeEnum.USER;
    }

    @Override
    public String authenticate(UserLoginDTO userLoginDTO) {
        // todo 查询管理端用户表，获取登录用户信息
        final UserLoginUser loginUser = new UserLoginUser();
        loginUser.setUserId(200047L);
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setName("用户端用户");
        loginUser.setXxx("用户端信息...");

        SaLoginModel saLoginModel = new SaLoginModel();
        saLoginModel.setTimeout(50000L);

        StpUtil.logout(loginUser.getUserId());
        StpUtil.login(loginUser.getUserId(), saLoginModel);
        StpUtil.getTokenSession().set("loginUser", loginUser);
        StpUtil.getTokenSession().set("client_type", userLoginDTO.getClientType());
        StpUtil.getTokenSession().set("device_type", userLoginDTO.getDeviceType());

        return StpUtil.getTokenValue();
    }

}
