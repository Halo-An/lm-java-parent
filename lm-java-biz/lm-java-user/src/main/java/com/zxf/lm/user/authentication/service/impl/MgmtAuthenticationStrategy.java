package com.zxf.lm.user.authentication.service.impl;

import cn.dev33.satoken.stp.SaLoginModel;
import cn.dev33.satoken.stp.StpUtil;
import com.zxf.lm.core.satoken.model.MgmtLoginUser;
import com.zxf.lm.user.authentication.model.dto.UserLoginDTO;
import com.zxf.lm.user.authentication.service.AuthenticationStrategy;
import com.zxf.lm.core.enums.ClientTypeEnum;
import org.springframework.stereotype.Component;

/**
 * 管理端认证策略
 *
 * @Author: leiming
 * @CreateTime: 2026-04-01  16:54
 */
@Component
public class MgmtAuthenticationStrategy implements AuthenticationStrategy {

    @Override
    public ClientTypeEnum support() {
        return ClientTypeEnum.MGMT;
    }

    @Override
    public String authenticate(UserLoginDTO userLoginDTO) {
        // todo 查询管理端用户表，获取登录用户信息
        final MgmtLoginUser loginUser = new MgmtLoginUser();
        loginUser.setUserId(200047L);
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setName("管理端用户");
        loginUser.setXxx("管理端信息...");

        // todo 登录验证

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
