package com.zxf.lm.core.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务异常
 *
 * @author xjr
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public final class BusinessException extends RuntimeException {

    /**
     * 默认错误编码
     */
    private static final int DEFAULT_HTTP_CODE = 500;

    /**
     * 序列化id
     */
    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private Integer code;

    /**
     * 错误提示
     */
    private String message;

    /**
     * 错误明细，内部调试错误
     */
    private String detailMessage;

    public BusinessException() {
        super();
        this.code = DEFAULT_HTTP_CODE;
    }

    public BusinessException(int httpCode) {
        this.code = httpCode;
    }

    public BusinessException(String msg) {
        this.message = msg;
        this.code = DEFAULT_HTTP_CODE;
    }

    public BusinessException(String msg, int httpCode) {
        this.message = msg;
        this.code = httpCode;
    }

    public BusinessException(String msg, Throwable cause) {
        this.message = msg;
        this.code = DEFAULT_HTTP_CODE;
    }

    public BusinessException(String msg, Throwable cause, int httpCode) {
        this.message = msg;
        this.code = httpCode;
    }

    public BusinessException(Throwable cause) {
        this.code = DEFAULT_HTTP_CODE;
    }

    public BusinessException(Throwable cause, int httpCode) {
        this.code = httpCode;
    }

    public String getDetailMessage() {
        return detailMessage;
    }

    public Integer getCode() {
        return code;
    }

    public BusinessException setDetailMessage(String detailMessage) {
        this.detailMessage = detailMessage;
        return this;
    }

    public static void fail(String msg) {
        throw new BusinessException(msg);
    }

    public static void fail(String msg, int httpCode) {
        throw new BusinessException(msg, httpCode);
    }
}
