package com.zxf.lm.core.enums;

import lombok.Getter;
import java.io.Serializable;

/**
 * 设备类型枚举
 */
@Getter
public enum DeviceTypeEnum implements Serializable {

    /**
     * PC
     */
    PC,

    /**
     * APP
     */
    APP,

    /**
     * H5
     */
    H5,

    /**
     * 微信小程序
     */
    WECHAT_MINI_PROGRAM,

    ;


}
