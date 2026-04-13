package com.zxf.lm.core.enums;

import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import java.util.Objects;
import java.util.Optional;

/**
 * 业务类型
 *
 * @Author: liuzhaosen
 * @CreateTime: 2025/6/18 17:11
 */
@Getter
public enum CustomerTypeEnum {

    HOUSE("HOUSE", "HOUSE", "HOUSE"),

    CAR("CAR", "CAR", "CAR"),

    CREDIT("CREDIT", "CREDIT", "CREDIT"),

    GJJ("GJJ", "GJJ", "GJJ"),

    QYD("QYD", "QYD", "QYD"),

    UN_KNOW("UN_KNOW", "UN_KNOW", "UN_KNOW");

    private final String desc;

    private final String value;

    private final String simpleDesc;

    CustomerTypeEnum(String desc, String value, String simpleDesc) {
        this.desc = desc;
        this.value = value;
        this.simpleDesc = simpleDesc;
    }

    public static CustomerTypeEnum getByValue(String value) {
        for (CustomerTypeEnum customerTypeEnum : CustomerTypeEnum.values()) {
            if (customerTypeEnum.getValue().equals(value)) {
                return customerTypeEnum;
            }
        }
        return UN_KNOW;
    }

    public static String getDescByName(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }
        for (CustomerTypeEnum customerTypeEnum : CustomerTypeEnum.values()) {
            if (Objects.equals(name, customerTypeEnum.name())) {
                return customerTypeEnum.getDesc();
            }
        }

        return "";
    }

    /**
     * 通过name获取
     *
     * @param name
     * @return
     */
    public static Optional<CustomerTypeEnum> getByName(String name) {
        for (CustomerTypeEnum customerTypeEnum : CustomerTypeEnum.values()) {
            if (Objects.equals(name, customerTypeEnum.name())) {
                return Optional.of(customerTypeEnum);
            }
        }
        return Optional.empty();
    }

}
