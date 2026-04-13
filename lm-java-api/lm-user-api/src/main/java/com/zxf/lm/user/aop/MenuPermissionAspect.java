package com.zxf.lm.user.aop;

import com.zxf.lm.core.exception.BusinessException;
import com.zxf.lm.core.exception.NotPermissionException;
import com.zxf.lm.core.satoken.utils.LoginHelper;
import com.zxf.lm.user.annotation.MenuCodeValue;
import com.zxf.lm.user.annotation.MenuPermission;
import com.zxf.lm.user.api.client.IPermissionClient;
import com.zxf.lm.user.api.dto.MenuCodeDTO;
import java.lang.reflect.Field;
import java.util.List;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 菜单权限校验切面
 * <p>使用方法：
 * 1.利用@MenuPermission注解添加到需要进行菜单权限校验的Controller方法开启菜单权限校验
 *   注：systemType参数可选，默认值为“SystemTypeEnum.lm 流量分发平台，如需改为电销平台系统或支持所有系统菜单权限校验，可传入“SystemTypeEnum.ALL”
 * 2.可通过一下三种方式的任意一种配置方式配置菜单权限校验：
 *  2.1 (推荐) 在接收请求入参类中直接继承#MenuCodeDTO类，自动获取前端传递的menuCode值进行菜单权限校验
 *  2.2 (可选) 如果请求参数类已继承过父类(无法继承MenuCodeDTO)或请求参数类中已存在menuCode参数，则可利用@MenuCodeValue注解标注在menuCode的入参值上，
 *  2.3 (可选) 如果后端已确定请求菜单，则可将菜单对应menuCode放入参数中
 * @author xjr
 * @see MenuPermission
 * @see MenuCodeValue
 * @see MenuCodeDTO
 */
@Slf4j
@Aspect
@Component
public class MenuPermissionAspect {

    @DubboReference
    private IPermissionClient permissionClient;

    @Before("@annotation(menuPermission)")
    public void beforeMethod(JoinPoint joinPoint, MenuPermission menuPermission) {
        ServletRequestAttributes srAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (srAttributes == null) {
            throw new BusinessException("无法获取用户无访问菜单权限判定参数");
        }
        // 获取请求菜单权限校验编码
        String permission = null;
        Object[] args = joinPoint.getArgs();
        try {
            for (Object object : args) {
                permission = getMenuCodeValue(object);
                if (StringUtil.isNotBlank(permission)) {
                    break;
                }
            }
        } catch (Exception e) {
            log.error("从请求参数中获取menuCode值失败", e);
        }
        // 如果自定义注解上配置了menuCode,则从注解获取
        if (StringUtil.isNotBlank(menuPermission.menuCode())) {
            permission = menuPermission.menuCode();
        }
        // 校验权限判定请求参数
        if (StringUtil.isBlank(permission)) {
            throw new NotPermissionException("请求无访问菜单权限判定参数");
        }

        List<String> userMenuCodePermission = permissionClient.getUserMenuCodePermission(LoginHelper.getUserId(), LoginHelper.getClientType());

        // 菜单权限menuCode=home的时候，不进行权限校验
        userMenuCodePermission.add("home");
        // 查看用户菜单权限是否包含请求菜单编码
        if (!userMenuCodePermission.contains(permission)) {
            throw new NotPermissionException("用户无访问菜单权限", permission);
        }
    }


    /**
     * 获取对象成员变量参数值
     *
     * @param object 获取值对象
     * @return 对象变量值
     */
    private String getMenuCodeValue(Object object) throws IllegalAccessException {
        // 判断是否继承类MenuCodeDTO类,如是获取父类的class对象
        Class<?> superclass = object.getClass().getSuperclass();
        // 使用isAssignableFrom来代替字符串比较
        if (!MenuCodeDTO.class.isAssignableFrom(object.getClass())) {
            // 未继承则获取当前参数类的Class对象
            superclass = object.getClass();
        } else {
            superclass = MenuCodeDTO.class;
        }
        // 获取类中的所有属性
        Field[] fields = superclass.getDeclaredFields();
        // 遍历属性
        for (Field field : fields) {
            // 判断属性是否有 MenuCodeValue 注解
            if (field.isAnnotationPresent(MenuCodeValue.class)) {
                // 设置属性可访问，以便修改属性值
                field.setAccessible(true);
                // 获取menuCode值∑
                return (String) field.get(object);
            }
        }
        return null;
    }
}
