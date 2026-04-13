package com.zxf.lm.user.authentication.model.dto;

import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.enums.DeviceTypeEnum;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @Author: leiming
 * @CreateTime: 2026-04-02  17:50
 */
@Data
public class UserLoginDTO {

    @NotEmpty(message = "手机号不能为空")
    private String mobile;

    @NotEmpty(message = "验证码不能为空")
    private String verifyCode;

    @NotNull(message = "端类型不能为空")
    private ClientTypeEnum clientType;

    @NotNull(message = "设备类型不能为空")
    private DeviceTypeEnum deviceType;

}
