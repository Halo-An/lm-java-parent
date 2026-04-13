package com.zxf.lm.core.enums;

import lombok.Getter;

/**
 * 归属状态
 *
 * @author liuzhaosen
 * @since 2025/9/23
 **/
@Getter
public enum BelongStatusEnum {

    /**
     * 预归属
     */
    PRE_BELONG("PRE_BELONG"),


    /**
     * 已归属
     */
    BELONGED("BELONGED");

    private final String desc;

    BelongStatusEnum(String desc) {
        this.desc = desc;
    }

}

