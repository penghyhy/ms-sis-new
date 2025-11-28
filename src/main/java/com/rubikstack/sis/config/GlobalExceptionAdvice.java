package com.rubikstack.sis.config;

import com.rubikstack.common.exception.BaseGlobalExceptionAdvice;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description 全局异常处理
 * @class GlobalExceptionAdvice
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 20:49
 */
@RestControllerAdvice
public class GlobalExceptionAdvice extends BaseGlobalExceptionAdvice {
    // 按业务需要可自定义
}
