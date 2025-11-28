package com.rubikstack.sis.insurance3.infrastructure.client;

import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.util.JsonUtils;
import com.rubikstack.sis.insurance3.common.util.SignUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 医保客户端模板类
 * 提供了发送HTTP POST请求的方法，用于调用医保接口。
 * 包含了请求日志记录、异常处理和响应解析等功能。
 */

@Component
@Slf4j
public class MedicalClientTemplate {

    @Autowired
    private RestTemplate medicalRestTemplate;

    @Autowired
    private MedicalLogService logService;

    /**
     * 发送HTTP POST请求
     */
    public <T> T postForObject(String requestId, String url, Object request,
                               Class<T> responseType, Map<String, String> headers) {

        // 记录HTTP请求日志（拦截器也会记录，这里作为备份）
        logService.logHttpRequest(requestId, url,
                JsonUtils.toJson(headers), JsonUtils.toJson(request));

        long startTime = System.currentTimeMillis();
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            if (headers != null) {
                headers.forEach(httpHeaders::set);
            }

            HttpEntity<Object> httpEntity = new HttpEntity<>(request, httpHeaders);
            ResponseEntity<T> response = medicalRestTemplate.postForEntity(url, httpEntity, responseType);

            // 记录HTTP响应日志
            logService.logHttpResponse(requestId, response.getStatusCodeValue(),
                    JsonUtils.toJson(response.getHeaders()), JsonUtils.toJson(response.getBody()));

            long costTime = System.currentTimeMillis() - startTime;
            log.info("医保接口调用成功 - requestId: {}, url: {}, 耗时: {}ms", requestId, url, costTime);

            return response.getBody();

        } catch (ResourceAccessException e) {
            // 网络连接异常
            long costTime = System.currentTimeMillis() - startTime;
            log.error("医保接口网络连接失败 - requestId: {}, url: {}, 耗时: {}ms", requestId, url, costTime, e);
            logService.logHttpResponse(requestId, 0, null, "网络连接失败: " + e.getMessage());
            throw new MedicalInsuranceException("NETWORK_ERROR", "医保接口网络连接失败: " + e.getMessage());

        } catch (HttpClientErrorException e) {
            // 4xx 客户端错误
            long costTime = System.currentTimeMillis() - startTime;
            log.warn("医保接口客户端错误 - requestId: {}, url: {}, 状态: {}, 耗时: {}ms",
                    requestId, url, e.getStatusCode(), costTime);
            logService.logHttpResponse(requestId, e.getRawStatusCode(),
                    JsonUtils.toJson(e.getResponseHeaders()), e.getResponseBodyAsString());
            throw new MedicalInsuranceException("CLIENT_ERROR",
                    String.format("医保接口客户端错误: %d %s", e.getRawStatusCode(), e.getStatusText()));

        } catch (HttpServerErrorException e) {
            // 5xx 服务端错误
            long costTime = System.currentTimeMillis() - startTime;
            log.error("医保接口服务端错误 - requestId: {}, url: {}, 状态: {}, 耗时: {}ms",
                    requestId, url, e.getStatusCode(), costTime);
            logService.logHttpResponse(requestId, e.getRawStatusCode(),
                    JsonUtils.toJson(e.getResponseHeaders()), e.getResponseBodyAsString());
            throw new MedicalInsuranceException("SERVER_ERROR",
                    String.format("医保接口服务端错误: %d %s", e.getRawStatusCode(), e.getStatusText()));

        } catch (Exception e) {
            // 其他异常
            long costTime = System.currentTimeMillis() - startTime;
            log.error("医保接口调用失败 - requestId: {}, url: {}, 耗时: {}ms", requestId, url, costTime, e);
            logService.logHttpResponse(requestId, 500, null, "调用失败: " + e.getMessage());
            throw new MedicalInsuranceException("MEDICAL_INTERFACE_ERROR", "医保接口调用失败: " + e.getMessage());
        }
    }

    /**
     * 发送带签名的请求
     */
    public <T> T postWithSign(String requestId, String url, Object request,
                              Class<T> responseType, String appId, String appSecret) {

        Map<String, String> headers = new HashMap<>();
        headers.put("App-Id", appId);
        headers.put("Timestamp", String.valueOf(System.currentTimeMillis()));

        // 生成签名
        String sign = SignUtils.generateSign(request, appSecret, headers.get("Timestamp"));
        headers.put("Sign", sign);

        return postForObject(requestId, url, request, responseType, headers);
    }

    /**
     * 发送GET请求
     */
    public <T> T getForObject(String requestId, String url, Class<T> responseType,
                              Map<String, String> headers, Map<String, Object> params) {

        // 构建带参数的URL
        String fullUrl = buildUrlWithParams(url, params);

        logService.logHttpRequest(requestId, fullUrl,
                JsonUtils.toJson(headers), null);

        long startTime = System.currentTimeMillis();
        try {
            HttpHeaders httpHeaders = new HttpHeaders();
            if (headers != null) {
                headers.forEach(httpHeaders::set);
            }

            HttpEntity<?> httpEntity = new HttpEntity<>(httpHeaders);
            ResponseEntity<T> response = medicalRestTemplate.exchange(
                    fullUrl, HttpMethod.GET, httpEntity, responseType);

            logService.logHttpResponse(requestId, response.getStatusCodeValue(),
                    JsonUtils.toJson(response.getHeaders()), JsonUtils.toJson(response.getBody()));

            long costTime = System.currentTimeMillis() - startTime;
            log.info("医保接口GET调用成功 - requestId: {}, url: {}, 耗时: {}ms", requestId, fullUrl, costTime);

            return response.getBody();

        } catch (Exception e) {
            long costTime = System.currentTimeMillis() - startTime;
            log.error("医保接口GET调用失败 - requestId: {}, url: {}, 耗时: {}ms", requestId, fullUrl, costTime, e);
            logService.logHttpResponse(requestId, 500, null, "GET调用失败: " + e.getMessage());
            throw new MedicalInsuranceException("GET_REQUEST_ERROR", "医保接口GET调用失败: " + e.getMessage());
        }
    }

    /**
     * 构建带参数的URL
     */
    private String buildUrlWithParams(String url, Map<String, Object> params) {
        if (params == null || params.isEmpty()) {
            return url;
        }

        StringBuilder urlBuilder = new StringBuilder(url);
        if (!url.contains("?")) {
            urlBuilder.append("?");
        } else {
            urlBuilder.append("&");
        }

        List<String> paramList = new ArrayList<>();
        params.forEach((key, value) -> {
            if (value != null) {
                paramList.add(key + "=" + encodeValue(value.toString()));
            }
        });

        urlBuilder.append(String.join("&", paramList));
        return urlBuilder.toString();
    }

    /**
     * URL编码
     */
    private String encodeValue(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
        } catch (UnsupportedEncodingException e) {
            log.warn("URL编码失败", e);
            return value;
        }
    }
}