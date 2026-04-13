package com.zxf.lm.core.enums;

import lombok.extern.slf4j.Slf4j;

/**
 * 时间单位枚举
 */
@Slf4j
public enum TimeUnitEnum {
    DAY("DAY", "DAY"),
    HOUR("HOUR", "HOUR");

    private final String code;

    private final String desc;

    TimeUnitEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
