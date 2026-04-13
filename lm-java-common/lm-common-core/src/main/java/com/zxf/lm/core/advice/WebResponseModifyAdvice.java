package com.zxf.lm.core.advice;

import com.zxf.lm.core.constant.Constants;
import com.zxf.lm.core.domain.ResponseEntity;
import org.slf4j.MDC;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * @Author: leiming
 * @CreateTime: 2024-07-24  15:38
 */
@RestControllerAdvice
public class WebResponseModifyAdvice implements ResponseBodyAdvice {

    @Override
    public boolean supports(MethodParameter returnType, Class converterType) {
        // 返回 class 为 ResponseEntity（带 traceId 属性） & converterType 为 Json 转换
        return returnType.getMethod().getReturnType().isAssignableFrom(ResponseEntity.class)
                && converterType.isAssignableFrom(MappingJackson2HttpMessageConverter.class);
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType, Class selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        // 设置 TraceId
        if (body instanceof ResponseEntity) {
            ((ResponseEntity<?>) body).setTraceId(MDC.get(Constants.TRACE_ID));
        }
        return body;
    }
}
