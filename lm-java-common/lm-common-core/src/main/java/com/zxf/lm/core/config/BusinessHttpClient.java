package com.zxf.lm.core.config;

import com.zxf.lm.core.exception.BusinessException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author: tangtj
 * @create: 2024-09-11 15:23
 **/
@Slf4j
@Component
public class BusinessHttpClient {

    private final OkHttpClient okHttpClient;

    @Autowired
    public BusinessHttpClient(OkHttpClient okHttpClient) {
        this.okHttpClient = okHttpClient;
    }

    /**
     * HTTP GET 请求
     * <p>请求失败时，返回 {@code null}</p>
     *
     * @param url url
     * @param params 参数 map
     * @return 返回值字符串
     */
    public String get(String url, Map<String, Object> params) {
        Request.Builder builder = new Request.Builder();
        String complexUrl;
        try {
            complexUrl = convertUrl(url, params);
        } catch (Exception e) {
            log.error("Convert url failed. `url`: `{}`. `parameters`: `{}`.", url, params, e);
            throw new BusinessException("Convert url failed.", e);
        }
        Request request = builder.url(complexUrl).build();
        return execute(request, "");
    }

    /**
     * HTTP get 请求
     * <p>请求失败时，返回 {@code null}</p>
     *
     * @param url url
     * @param headers 请求头 map
     * @param body 请求 body 数据
     * @return 返回值字符串
     */
    public String get(String url, Map<String, String> headers, String body) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        Request request = buildGetRequest(url, headers, body);
        return execute(request, body);
    }

    /**
     * HTTP POST 请求
     * <p>请求失败时，返回 {@code null}</p>
     *
     * @param url url
     * @param headers 请求头 map
     * @param body 请求 body 数据
     * @return 返回值字符串
     */
    public String post(String url, Map<String, String> headers, String body) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        Request request = buildPostRequest(url, headers, body);
        return execute(request, body);
    }

    /**
     * HTTP POST Form 请求
     * <p>请求失败时，返回 {@code null}</p>
     *
     * @param url url
     * @param headers 请求头 map
     * @param formData 请求 form 数据
     * @return 返回值字符串
     */
    public String post(String url, Map<String, String> headers, Map<String, String> formData) {
        if (headers == null) {
            headers = new HashMap<>();
        }
        Request.Builder builder = new Request.Builder();
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }
        FormBody.Builder formBodyBuilder = new FormBody.Builder();
        for (Map.Entry<String, String> entry : formData.entrySet()) {
            formBodyBuilder.add(entry.getKey(), entry.getValue());
        }
        FormBody formBody = formBodyBuilder.build();
        Request request = builder.url(url).post(formBody).build();
        return execute(request, formData.toString());
    }

    private Request buildPostRequest(String url, Map<String, String> headers, String body) {
        Request.Builder builder = new Request.Builder();
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }
        RequestBody requestBody = RequestBody.create(body.getBytes(StandardCharsets.UTF_8));
        return builder.url(url).post(requestBody).build();
    }

    private Request buildGetRequest(String url, Map<String, String> headers, String body) {
        Request.Builder builder = new Request.Builder();
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            builder.addHeader(entry.getKey(), entry.getValue());
        }
        RequestBody requestBody = RequestBody.create(body.getBytes(StandardCharsets.UTF_8));

        return builder.url(url).post(requestBody).build();
    }

    private String convertUrl(String url, Map<String, Object> params) throws UnsupportedEncodingException {
        if (params == null || params.isEmpty()) {
            return url;
        }
        StringBuilder queryParams = new StringBuilder(url);
        queryParams.append("?");
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            queryParams.append(entry.getKey()).append("=").append(URLEncoder.encode(entry.getValue().toString(), "utf-8")).append("&");

        }
        queryParams.deleteCharAt(queryParams.length() - 1);
        return queryParams.toString();
    }

    private String execute(Request request, String body) {
        long startTime = System.currentTimeMillis();
        Response response = null;
        try {
            response = okHttpClient.newCall(request).execute();
            if (response.isSuccessful()) {
                ResponseBody responseBody = response.body();
                String result = responseBody == null ? null : responseBody.string();
                log.info("Execute request success. `request`: `{}`. `body`: `{}`. `response`: `{}`. `cost`:`{}ms`.",
                        request, body, result, System.currentTimeMillis() - startTime);
                return result;
            } else {
                log.error("Execute request failed. `request`: `{}`. `body`: `{}`. `response`: `{}`. `cost`:`{}ms`.",
                        request, body, response, System.currentTimeMillis() - startTime);
                throw new BusinessException("Execute request failed.");
            }
        } catch (Exception e) {
            log.error("Execute request failed. `request`: `{}`. `body`: `{}`. `response`: `{}`.", request, body, response, e);
            throw new BusinessException("Execute request failed.", e);
        } finally {
            if (response != null) {
                response.close();
            }
        }
    }
}

