package com.zxf.lm.core.ratelimit.exception;

import lombok.Getter;
import java.io.Serial;

/**
 * 限流异常
 * @author dl
 * @since 2025-8-27 10:49:31
 */
@Getter
public class RateLimitException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String limitType;

    /**
     * 默认错误编码
     */
    private static final int DEFAULT_HTTP_CODE = 429;

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误提示
     */
    private String message;

    public RateLimitException() {
        super();
        this.limitType = "UNKNOWN";
        this.code = DEFAULT_HTTP_CODE;
    }

    public RateLimitException(String message) {
        this.message = message;
        this.limitType = "UNKNOWN";
        this.code = DEFAULT_HTTP_CODE;
    }

    public RateLimitException(String message, String limitType) {
        this.message = message;
        this.limitType = limitType;
        this.code = DEFAULT_HTTP_CODE;
    }

    public RateLimitException(String message, Throwable cause) {
        this.message = message;
        this.limitType = "UNKNOWN";
        this.code = DEFAULT_HTTP_CODE;
    }

}
