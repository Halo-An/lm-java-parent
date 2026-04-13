package com.zxf.lm.user.handler;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.zxf.lm.core.domain.ResponseEntity;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Objects;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author xjr
 */
@Slf4j
@Order(1)
@RestControllerAdvice
public class UaaExceptionHandler {

    /**
     * 全局异常信息
     */
    private static final String SYSTEM_ERROR_MESSAGE = "系统异常，请稍后再试!";


    /**
     * 校验异常处理
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> handleBindException(BindException e) {
        log.error("校验异常:", e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return ResponseEntity.validFail(message);
    }

    /**
     * 方法参数验证异常处理
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        log.error("方法参数验证异常:", e);
        String message = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        return ResponseEntity.validFail(message);
    }

    /**
     * json转换异常处理
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> handleMethodArgumentNotValidException(HttpMessageNotReadableException e) {
        Throwable rootCause = e.getRootCause();
        if (rootCause instanceof InvalidFormatException) {
            String userMessage = getMessage((InvalidFormatException) rootCause);
            String format = "HttpMessageNotReadableException-InvalidFormatException（Http消息不可读异常-无效格式异常）：%s";
            String errorMessage = String.format(format, e.getMessage());
            log.error(errorMessage);
            return ResponseEntity.validFail(userMessage);
        }
        String userMessage = "Http消息不可读异常！请检查请求方式是否正确";
        String errorMessage = String.format("HttpMessageNotReadableException（Http消息不可读异常）：%s", e.getMessage());
        log.error(errorMessage);
        return ResponseEntity.validFail(userMessage);
    }

    /**
     * 全局异常处理
     *
     * @param exception 全局异常信息
     * @return 处理后响应
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> error(Exception exception) {
        log.error("全局异常:", exception);
        return ResponseEntity.fail(SYSTEM_ERROR_MESSAGE);
    }

    /**
     * 类型转换异常提示语
     *
     * @param rootCause
     * @return
     */
    private String getMessage(InvalidFormatException rootCause) {
        // 目标类型
        Class<?> targetType = rootCause.getTargetType();
        // 目标类型提示信息
        String targetTypeNotification = "";
        if (targetType == BigInteger.class || targetType == Integer.class || targetType == Long.class
                || targetType == Short.class || targetType == Byte.class) {
            targetTypeNotification = "参数类型应为：整数；";
        } else if (targetType == BigDecimal.class || targetType == Double.class || targetType == Float.class) {
            targetTypeNotification = "参数类型应为：数值；";
        } else if (targetType.isEnum()) {
            String name = rootCause.getTargetType().getName();
            int lastIndex = name.lastIndexOf('.');
            targetTypeNotification = "参数类型应为: " + name.substring(lastIndex + 1) + "枚举值,";
        }
        Object value = rootCause.getValue();

        return String.format("参数格式错误！%s当前输入参数：[%s]", targetTypeNotification, value);
    }
}
