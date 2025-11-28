package com.rubikstack.sis.insurance3.adapter.config;

import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.ResponseErrorHandler;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class MedicalConfig {

    @Bean
    @ConfigurationProperties(prefix = "medical.beijing")
    public BeijingMedicalProperties beijingMedicalProperties() {
        return new BeijingMedicalProperties();
    }

    @Bean
    @ConfigurationProperties(prefix = "medical.shanghai")
    public ShanghaiMedicalProperties shanghaiMedicalProperties() {
        return new ShanghaiMedicalProperties();
    }

    @Bean
    public RestTemplate medicalRestTemplate(MedicalRequestInterceptor medicalRequestInterceptor) {
        RestTemplate restTemplate = new RestTemplate();

        // 配置连接池
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setConnectTimeout(30000); // 连接超时30秒
        factory.setConnectionRequestTimeout(30000); // 请求超时30秒
        factory.setReadTimeout(60000); // 读取超时60秒

        restTemplate.setRequestFactory(factory);

        // 添加拦截器
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>();
        interceptors.add(medicalRequestInterceptor);
        restTemplate.setInterceptors(interceptors);

        // 设置错误处理器
        restTemplate.setErrorHandler(new MedicalResponseErrorHandler());

        return restTemplate;
    }

    /**
     * 自定义错误处理器
     */
    private static class MedicalResponseErrorHandler implements ResponseErrorHandler {

        @Override
        public boolean hasError(ClientHttpResponse response) throws IOException {
            // 只有5xx状态码才认为是错误，4xx状态码（如400、401）由业务逻辑处理
            return response.getRawStatusCode() >= 500;
        }

        @Override
        public void handleError(ClientHttpResponse response) throws IOException {
            // 对于5xx错误，抛出异常
            HttpStatus statusCode = response.getStatusCode();
            String statusText = response.getStatusText();
            String responseBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);

            throw new MedicalInsuranceException("HTTP_REQUEST_ERROR",
                    String.format("HTTP请求失败: %d %s, 响应: %s",
                            statusCode.value(), statusText, responseBody));
        }
    }
}