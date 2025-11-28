package com.rubikstack.sis.insurance3.common.exception;

import com.rubikstack.sis.insurance3.common.result.CommonResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

/**
 * 全局异常处理器
 * 处理系统中抛出的各种异常，包括医保业务异常、HTTP客户端异常、资源访问异常和其他系统异常。
 * 记录异常日志并返回统一的错误响应。
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(MedicalInsuranceException.class)
    public CommonResult<Void> handleMedicalInsuranceException(MedicalInsuranceException e) {
        log.warn("医保业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return CommonResult.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(HttpClientErrorException.class)
    public CommonResult<Void> handleHttpClientErrorException(HttpClientErrorException e) {
        log.error("HTTP客户端异常: status={}, response={}", e.getStatusCode(), e.getResponseBodyAsString());
        return CommonResult.fail("HTTP_CLIENT_ERROR", "医保接口HTTP调用失败: " + e.getStatusCode());
    }

    @ExceptionHandler(ResourceAccessException.class)
    public CommonResult<Void> handleResourceAccessException(ResourceAccessException e) {
        log.error("资源访问异常", e);
        return CommonResult.fail("RESOURCE_ACCESS_ERROR", "医保接口网络连接失败");
    }

    @ExceptionHandler(Exception.class)
    public CommonResult<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return CommonResult.fail("SYSTEM_ERROR", "系统繁忙，请稍后重试");
    }
}