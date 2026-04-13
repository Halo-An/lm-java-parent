package com.zxf.lm.core.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 无权限异常
 *
 * @author xjr
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public final class NotPermissionException extends RuntimeException {
    /**
     * 默认错误编码
     */
    private static final int DEFAULT_HTTP_CODE = 403;

    /**
     * 序列化id
     */
    private static final long serialVersionUID = 1L;

    /**
     * 默认信息
     */
    private static final String DEFAULT_MESSAGE = "No permission";

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误提示
     */
    private String message;

    /**
     * 菜单
     */
    private String menuCode;


    public NotPermissionException() {
        this.message = DEFAULT_MESSAGE;
        this.code = DEFAULT_HTTP_CODE;
    }

    public NotPermissionException(String msg) {
        this.message = msg;
        this.code = DEFAULT_HTTP_CODE;
    }

    public NotPermissionException(String msg, String menuCode) {
        this.message = msg;
        this.code = DEFAULT_HTTP_CODE;
        this.menuCode = menuCode;
    }


    public NotPermissionException(String msg, Throwable cause) {
        this.message = msg;
        this.code = DEFAULT_HTTP_CODE;
    }

    public NotPermissionException(Throwable cause) {
        this.code = DEFAULT_HTTP_CODE;
    }


    public Integer getCode() {
        return code;
    }


    public static void fail(String msg) {
        throw new BusinessException(msg);
    }
}
