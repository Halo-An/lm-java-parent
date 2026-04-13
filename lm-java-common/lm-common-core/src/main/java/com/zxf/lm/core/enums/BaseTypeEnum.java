package com.zxf.lm.core.enums;

import lombok.Getter;

/**
 * @author: tangtj
 * @create: 2024-07-22 14:30
 **/
@Getter
public enum BaseTypeEnum {

    FALSE(0, false),

    TRUE(1, true),
    ;

    private final int code;

    private final Boolean value;

    BaseTypeEnum(int code, boolean value) {
        this.code = code;
        this.value = value;
    }

    public static BaseTypeEnum get(int code) {
        for (BaseTypeEnum one : BaseTypeEnum.values()) {
            if (one.getCode() == code) {
                return one;
            }
        }
        return BaseTypeEnum.FALSE;
    }

    public static BaseTypeEnum get(boolean value) {
        for (BaseTypeEnum one : BaseTypeEnum.values()) {
            if (one.getValue() == value) {
                return one;
            }
        }
        return BaseTypeEnum.FALSE;
    }
}
