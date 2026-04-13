package com.lm.lock.enums;

/**
 * key 的前缀类型
 *
 * @Author: lzs
 * @CreateTime: 2024/8/29 18:24
 */
public enum PrefixType {

    /**
     * 类名 + 方法名
     */
    CLASS_METHOD,

    /**
     * 类名
     */
    CLASS,

    /**
     * 方法名
     */
    METHOD,

    /**
     * 自定义
     */
    CUSTOM;

}
