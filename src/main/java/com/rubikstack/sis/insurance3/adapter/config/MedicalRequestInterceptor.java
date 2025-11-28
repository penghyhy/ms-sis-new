package com.rubikstack.sis.insurance3.adapter.config;

import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.common.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;


/**
 * 医保请求拦截器
 * 用于在发送HTTP请求前记录请求信息和在接收响应后记录响应信息。
 * 包含了请求日志记录、异常处理和响应解析等功能。
 */
@Component
@Slf4j
public class MedicalRequestInterceptor implements ClientHttpRequestInterceptor {

    @Autowired
    private MedicalLogService logService;

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String requestId = generateRequestId();
        long startTime = System.currentTimeMillis();

        // 记录请求信息
        logRequest(request, body, requestId);

        try {
            // 执行请求
            ClientHttpResponse response = execution.execute(request, body);

            // 记录响应信息
            logResponse(request, response, requestId, startTime);

            return response;

        } catch (IOException e) {
            // 记录异常信息
            logError(request, e, requestId, startTime);
            throw e;
        }
    }

    /**
     * 记录请求信息
     */
    private void logRequest(HttpRequest request, byte[] body, String requestId) {
        try {
            String url = request.getURI().toString();
            String method = request.getMethod().name();
            String headers = getHeadersString(request.getHeaders());
            String requestBody = body.length > 0 ? new String(body, StandardCharsets.UTF_8) : null;

            log.debug("HTTP请求开始 - requestId: {}, method: {}, url: {}", requestId, method, url);

            // 记录到接口日志
            logService.logHttpRequest(requestId, url, headers, requestBody);

        } catch (Exception e) {
            log.warn("记录HTTP请求日志失败", e);
        }
    }

    /**
     * 记录响应信息
     */
    private void logResponse(HttpRequest request, ClientHttpResponse response, String requestId, long startTime) {
        try {
            long costTime = System.currentTimeMillis() - startTime;
            String url = request.getURI().toString();
            int statusCode = response.getRawStatusCode();
            String headers = getHeadersString(response.getHeaders());

            // 读取响应体（注意：这会消耗流，需要包装响应）
            String responseBody = readResponseBody(response);

            log.debug("HTTP请求完成 - requestId: {}, url: {}, status: {}, costTime: {}ms",
                    requestId, url, statusCode, costTime);

            // 记录到接口日志
            logService.logHttpResponse(requestId, statusCode, headers, responseBody);

        } catch (Exception e) {
            log.warn("记录HTTP响应日志失败", e);
        }
    }

    /**
     * 记录异常信息
     */
    private void logError(HttpRequest request, Exception e, String requestId, long startTime) {
        try {
            long costTime = System.currentTimeMillis() - startTime;
            String url = request.getURI().toString();

            log.error("HTTP请求失败 - requestId: {}, url: {}, costTime: {}ms, error: {}",
                    requestId, url, costTime, e.getMessage(), e);

            // 记录到接口日志
            logService.logHttpResponse(requestId, 500, null, e.getMessage());

        } catch (Exception ex) {
            log.warn("记录HTTP异常日志失败", ex);
        }
    }

    /**
     * 读取响应体内容
     */
    private String readResponseBody(ClientHttpResponse response) throws IOException {
        try {
            // 创建响应包装器，以便多次读取响应体
            BufferingClientHttpResponseWrapper responseWrapper =
                    new BufferingClientHttpResponseWrapper(response);

            InputStream responseBody = responseWrapper.getBody();
            if (responseBody != null) {
                String body = StreamUtils.copyToString(responseBody, StandardCharsets.UTF_8);

                // 重新设置响应体，以便后续读取
                responseWrapper.setBody(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));

                return body;
            }
            return null;
        } catch (Exception e) {
            log.warn("读取响应体失败", e);
            return null;
        }
    }

    /**
     * 将请求头转换为字符串
     */
    private String getHeadersString(HttpHeaders headers) {
        try {
            if (headers == null || headers.isEmpty()) {
                return "{}";
            }

            Map<String, String> headerMap = new HashMap<>();
            headers.forEach((key, values) -> {
                if (values != null && !values.isEmpty()) {
                    // 敏感信息脱敏处理
                    if (isSensitiveHeader(key)) {
                        headerMap.put(key, "***");
                    } else {
                        headerMap.put(key, String.join(",", values));
                    }
                }
            });

            return JsonUtils.toJson(headerMap);
        } catch (Exception e) {
            log.warn("转换请求头失败", e);
            return "{}";
        }
    }

    /**
     * 判断是否为敏感请求头
     */
    private boolean isSensitiveHeader(String headerName) {
        if (headerName == null) {
            return false;
        }

        String lowerHeader = headerName.toLowerCase();
        return lowerHeader.contains("auth") ||
                lowerHeader.contains("token") ||
                lowerHeader.contains("key") ||
                lowerHeader.contains("secret") ||
                lowerHeader.contains("password");
    }

    /**
     * 生成请求ID
     */
    private String generateRequestId() {
        return "HTTP" + System.currentTimeMillis() +
                String.format("%04d", (int)(Math.random() * 10000));
    }

    /**
     * 响应包装器，用于多次读取响应体
     */
    private static class BufferingClientHttpResponseWrapper implements ClientHttpResponse {
        private final ClientHttpResponse response;
        private byte[] body;

        public BufferingClientHttpResponseWrapper(ClientHttpResponse response) {
            this.response = response;
        }

        @Override
        public HttpStatus getStatusCode() throws IOException {
            return response.getStatusCode();
        }

        @Override
        public int getRawStatusCode() throws IOException {
            return response.getRawStatusCode();
        }

        @Override
        public String getStatusText() throws IOException {
            return response.getStatusText();
        }

        @Override
        public void close() {
            response.close();
        }

        @Override
        public InputStream getBody() throws IOException {
            if (body == null) {
                body = StreamUtils.copyToByteArray(response.getBody());
            }
            return new ByteArrayInputStream(body);
        }

        public void setBody(InputStream bodyStream) throws IOException {
            this.body = StreamUtils.copyToByteArray(bodyStream);
        }

        @Override
        public HttpHeaders getHeaders() {
            return response.getHeaders();
        }
    }
}
