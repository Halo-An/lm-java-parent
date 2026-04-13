package com.zxf.lm.user.annotation;

import com.zxf.lm.core.enums.ClientTypeEnum;
import com.zxf.lm.core.enums.DeviceTypeEnum;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 菜单权限注解
 *
 * @author xjr
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ClientTypeAuth {

    ClientTypeEnum[] allowedClientType() default {};

    DeviceTypeEnum[] allowedDeviceType() default {};


}
