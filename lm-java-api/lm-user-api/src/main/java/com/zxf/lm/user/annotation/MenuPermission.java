package com.zxf.lm.user.annotation;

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
public @interface MenuPermission {
    /**
     * 菜单编码
     *
     * @return
     */
    String menuCode() default "";

}
