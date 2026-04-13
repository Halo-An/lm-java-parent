package com.zxf.lm.user.authentication.service;

import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.user.authentication.model.dto.UserLoginDTO;

/**
 * @Author: leiming
 * @CreateTime: 2026-04-01  16:49
 */
public interface AuthenticationStrategy {

    /**
     * 支持哪种端类型
     */
    ClientTypeEnum support();

    /**
     * 执行认证
     */
    String authenticate(UserLoginDTO userLoginDTO);

}
