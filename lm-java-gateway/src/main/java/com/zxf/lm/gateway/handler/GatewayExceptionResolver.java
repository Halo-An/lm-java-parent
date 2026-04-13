package com.zxf.lm.gateway.handler;

import com.alibaba.fastjson2.JSONObject;
import com.zxf.lm.gateway.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;
import java.nio.charset.StandardCharsets;
import java.util.Objects;


/**
 * 统一异常处理类
 *
 * @author xjr
 */
@Order(-2)
@Slf4j
@Component
public class GatewayExceptionResolver implements WebExceptionHandler {

    /**
     * 默认错误编码
     */
    private static final int DEFAULT_ERROR_HTTP_CODE = 500;

    /**
     * 全局异常信息
     */
    private static final String SYSTEM_ERROR_MESSAGE = "系统异常，请稍后再试!";


    /**
     * 找不到资源信息
     */
    private static final String NOT_FOUND_MESSAGE = "找不到请求资源!  url:";

    /**
     * 服务不可用信息
     */
    private static final String SERVICE_UNAVAILABLE_MESSAGE = "子服务%s暂不可用，请稍后再试!";


    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable throwable) {
        // 处理异常，并构造统一的异常响应体
        ServerHttpResponse response = exchange.getResponse();
        ServerHttpRequest request = exchange.getRequest();
        response.setStatusCode(HttpStatus.OK);
        // 检查业务异常类型
        if (throwable instanceof BusinessException) {
            log.error("gateway业务异常处理:", throwable);
            BusinessException ex = (BusinessException) throwable;
            // 发送自定义的错误响应体
            JSONObject errorMessage = new JSONObject();
            errorMessage.put("code", ex.getCode());
            errorMessage.put("msg", ex.getMessage());
            // 设置响应体并发送
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            DataBuffer buffer = response.bufferFactory().wrap(errorMessage.toJSONString().getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }

        if (throwable instanceof ResponseStatusException) {
            log.error("gateway响应状态异常处理:", throwable);
            ResponseStatusException ex = (ResponseStatusException) throwable;
            if (ex.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                // 发送自定义的错误响应体
                JSONObject errorMessage = new JSONObject();
                errorMessage.put("code", ex.getStatusCode().value());
                errorMessage.put("msg", NOT_FOUND_MESSAGE + request.getURI());
                // 设置响应体并发送
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                DataBuffer buffer = response.bufferFactory().wrap(errorMessage.toJSONString().getBytes(StandardCharsets.UTF_8));
                return response.writeWith(Mono.just(buffer));
            }
            if (ex.getStatusCode().value() == HttpStatus.SERVICE_UNAVAILABLE.value()) {
                // 发送自定义的错误响应体
                JSONObject errorMessage = new JSONObject();
                errorMessage.put("code", DEFAULT_ERROR_HTTP_CODE);
                errorMessage.put("msg", String.format(SERVICE_UNAVAILABLE_MESSAGE,
                        Objects.requireNonNull(ex.getMessage()).substring(ex.getMessage().indexOf("for") + 3, ex.getMessage().length() - 1)));
                // 设置响应体并发送
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
                DataBuffer buffer = response.bufferFactory().wrap(errorMessage.toJSONString().getBytes(StandardCharsets.UTF_8));
                return response.writeWith(Mono.just(buffer));
            }
        }
        // 检查其他异常统一处理
        if (throwable instanceof Exception) {
            log.error("gateway全局异常处理:", throwable);
            // 发送自定义的错误响应体
            JSONObject errorMessage = new JSONObject();
            errorMessage.put("code", DEFAULT_ERROR_HTTP_CODE);
            errorMessage.put("msg", SYSTEM_ERROR_MESSAGE);
            // 设置响应体并发送
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            DataBuffer buffer = response.bufferFactory().wrap(errorMessage.toJSONString().getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }
        return null;
    }
}
