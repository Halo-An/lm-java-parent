package com.zxf.lm.core.domain;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zxf.lm.core.config.CodeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应体。
 *
 * @author xjr
 */
@ApiModel("Response Entity")
@Data
@NoArgsConstructor
public class ResponseEntity<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final int SUCCESS = 200;
    public static final int FAIL = 500;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int BAD_REQUEST = 400;
    public static final int NOT_FOUND = 404;
    public static final int UNPROCESSABLE_ENTITY = 422;
    public static final int GRAPHIC_VERIFICATION_ERROR = 1001;
    public static final int BELONG_TO_ORIGIN_ORG_ERROR = 1002;

    @ApiModelProperty(value = "Response code", example = "200", required = true, allowableValues = "200,404,401,403,400,500")
    @JsonSerialize(using = CodeSerializer.class)
    private int code;

    @ApiModelProperty(value = "Response message", required = true, example = "操作成功")
    private String msg;

    @ApiModelProperty(value = "Response data")
    private T data;

    @ApiModelProperty(value = "Trace id")
    private String traceId;

    public static <T> ResponseEntity<T> ok() {
        return restResult(null, SUCCESS, "操作成功");
    }

    public static <T> ResponseEntity<T> ok(T data) {
        return restResult(data, SUCCESS, "操作成功");
    }

    public static <T> ResponseEntity<T> ok(String msg) {
        return restResult(null, SUCCESS, msg);
    }

    public static <T> ResponseEntity<T> ok(String msg, T data) {
        return restResult(data, SUCCESS, msg);
    }

    public static <T> ResponseEntity<T> fail() {
        return restResult(null, FAIL, "操作失败");
    }

    public static <T> ResponseEntity<T> fail(String msg) {
        return restResult(null, FAIL, msg);
    }

    public static <T> ResponseEntity<T> fail(T data) {
        return restResult(data, FAIL, "操作失败");
    }

    public static <T> ResponseEntity<T> fail(String msg, T data) {
        return restResult(data, FAIL, msg);
    }

    public static <T> ResponseEntity<T> fail(int code, String msg) {
        return restResult(null, code, msg);
    }

    public static <T> ResponseEntity<T> fail(int code, String msg, T data) {
        return restResult(data, code, msg);
    }

    public static <T> ResponseEntity<T> notPermission() {
        return restResult(null, FORBIDDEN, "");
    }

    public static <T> ResponseEntity<T> notPermission(String msg) {
        return restResult(null, FORBIDDEN, msg);
    }

    public static <T> ResponseEntity<T> notPermission(T data) {
        return restResult(data, FORBIDDEN, "无权限访问");
    }

    public static <T> ResponseEntity<T> notPermission(String msg, T data) {
        return restResult(data, FORBIDDEN, "无权限访问," + msg);
    }

    public static <T> ResponseEntity<T> validFail(String msg) {
        return restResult(null, BAD_REQUEST, msg);
    }

    public static <T> ResponseEntity<T> validFail(String msg, T data) {
        return restResult(data, BAD_REQUEST, msg);
    }

    public static <T> ResponseEntity<T> notLogin() {
        return restResult(null, UNAUTHORIZED, "Not logged in");
    }

    public static <T> ResponseEntity<T> notLogin(String msg) {
        return restResult(null, UNAUTHORIZED, msg);
    }

    public static <T> ResponseEntity<T> notLogin(T data) {
        return restResult(data, UNAUTHORIZED, "Not logged in");
    }

    public static <T> ResponseEntity<T> notLogin(String msg, T data) {
        return restResult(data, UNAUTHORIZED, msg);
    }

    private static <T> ResponseEntity<T> restResult(T data, int code, String msg) {
        ResponseEntity<T> r = new ResponseEntity<>();
        r.setCode(code);
        r.setData(data);
        r.setMsg(msg);
        return r;
    }

    public static <T> Boolean isError(ResponseEntity<T> ret) {
        return !isSuccess(ret);
    }

    public static <T> Boolean isSuccess(ResponseEntity<T> ret) {
        return ResponseEntity.SUCCESS == ret.getCode();
    }
}
