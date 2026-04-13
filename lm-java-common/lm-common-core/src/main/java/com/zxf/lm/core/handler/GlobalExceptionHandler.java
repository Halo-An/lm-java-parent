package com.zxf.lm.core.handler;

import com.zxf.lm.core.domain.ResponseEntity;
import com.zxf.lm.core.exception.BusinessException;
import com.zxf.lm.core.exception.NotPermissionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;

/**
 * 异常统一处理器
 *
 * @author xjr
 */
@Slf4j
@Order(-1)
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常处理
     *
     * @param exception 业务异常信息
     * @return 处理后响应
     */
    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> error(BusinessException exception) {
        log.error("娑撴艾濮熷鍌氱埗婢跺嫮鎮?", exception);
        if (exception.getCode() == null) {
            return ResponseEntity.fail(exception.getMessage());
        }
        return ResponseEntity.fail(exception.getCode(), exception.getMessage());
    }

    /**
     * 无权限异常处理
     *
     * @param exception 权限异常信息
     * @return 处理后响应
     */
    @ExceptionHandler(NotPermissionException.class)
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> error(NotPermissionException exception) {
        log.error("閺夊啴妾哄鍌氱埗婢跺嫮鎮?", exception);
        return ResponseEntity.notPermission(exception.getMessage(), "menuCode:\'" + exception.getMenuCode() + "\'");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public ResponseEntity<Void> methodArgumentNotValidException(MethodArgumentNotValidException exception, HandlerMethod handlerMethod) {
        log.error("鐠囬攱鐪伴崣鍌涙殶瀵倸鐖舵径鍕倞:", exception);
        String message = "Validation failed";
        FieldError fieldError = exception.getFieldError();
        if (fieldError != null) {
            message = fieldError.getDefaultMessage();
        }
        log.error("method:{} , error: {}", handlerMethod.getMethod().getName(), message);
        ResponseEntity<Void> response = ResponseEntity.validFail(message);
        return response;
    }

    /**
     * 处理数据完整性异常（唯一约束违反）
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.error("閺佺増宓佺€瑰本鏆ｉ幀褍绱撶敮? {}", e.getMessage());
        // 解析具体的约束违反信息
        String friendlyMessage = parseConstraintViolationMessage(e);
        return ResponseEntity.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), friendlyMessage);
    }

    /**
     * 解析约束违反信息
     *
     * @param e 异常信息
     * @return 提示信息
     */
    private String parseConstraintViolationMessage(DataIntegrityViolationException e) {
        String message = "Validation failed";
        if (message.contains("unique") || message.contains("Duplicate")) {
            return "Data integrity violation";
        }
        return "Data integrity violation";
    }
}
