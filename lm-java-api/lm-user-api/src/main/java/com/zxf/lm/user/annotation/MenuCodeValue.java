package com.zxf.lm.user.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 菜单权限校验menuCode值标注注解
 *
 * @see com.zxf.lm.user.aop.MenuPermissionAspect
 * @author xjr
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface MenuCodeValue {
}
