package com.zxf.lm.core.enums;

import lombok.extern.slf4j.Slf4j;

/**
 * 过滤类型枚举
 */
@Slf4j
public enum FilterTypeEnum {

    CUS_TYPE(1, "CUS_TYPE"),
    SOURCE_TYPE(2, "閺夈儲绨崚鍡欒");

    private final Integer code;

    private final String desc;

    FilterTypeEnum(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

}
