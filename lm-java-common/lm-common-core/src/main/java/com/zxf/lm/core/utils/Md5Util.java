package com.zxf.lm.core.utils;

import com.alibaba.nacos.common.utils.MD5Utils;
import java.security.NoSuchAlgorithmException;

/**
 * @description: Md5Util
 * @author: zxj
 * @create: 2024/7/24 15:44
 **/
public class Md5Util {


    /**
     * MD5加密
     *
     * @param mobile 电话
     * @return md5加密后的字符串
     */
    public static String md5(String mobile) {
        try {
            return MD5Utils.md5Hex(mobile.getBytes());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
