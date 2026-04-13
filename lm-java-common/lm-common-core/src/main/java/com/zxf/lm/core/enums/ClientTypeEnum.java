package com.zxf.lm.core.enums;

import lombok.Getter;
import java.io.Serializable;

/**
 * 端类型枚举
 */
@Getter
public enum ClientTypeEnum implements Serializable {

    /**
     * 用户端
     */
    USER,

    /**
     * 管理端
     */
    MGMT,

    /**
     * 机构端
     */
    ORG,

    ;


}
