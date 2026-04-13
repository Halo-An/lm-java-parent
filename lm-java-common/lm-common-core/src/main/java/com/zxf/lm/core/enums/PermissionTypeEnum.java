package com.zxf.lm.core.enums;

import lombok.Getter;

/**
 * 权限类型
 *
 * @Author: liuzhaosen
 * @CreateTime: 2025/7/17 14:25
 */
@Getter
public enum PermissionTypeEnum {

    /**
     * 无权限
     */
    NONE,

    /**
     * 全部权限
     */
    ALL,

    /**
     * 自定义权限范围
     */
    CUSTOM;

}
