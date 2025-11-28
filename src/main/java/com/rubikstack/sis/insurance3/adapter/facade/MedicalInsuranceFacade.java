package com.rubikstack.sis.insurance3.adapter.facade;

import com.alibaba.fastjson.JSONArray;
import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.adapter.domain.vo.MedicalResponseVO;
import com.rubikstack.sis.insurance3.adapter.ratelimit.RateLimitManager;
import com.rubikstack.sis.insurance3.adapter.service.MedicalLogService;
import com.rubikstack.sis.insurance3.adapter.service.MedicalTransactionService;
import com.rubikstack.sis.insurance3.adapter.strategy.context.MedicalStrategyContext;
import com.rubikstack.sis.insurance3.common.exception.ErrorCode;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.security.SecurityValidationResult;
import com.rubikstack.sis.insurance3.common.security.SecurityValidator;
import com.rubikstack.sis.insurance3.common.validation.HisRequestValidator;
import com.rubikstack.sis.insurance3.common.validation.ValidationResult;
import com.rubikstack.sis.insurance3.infrastructure.service.RateLimiterService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 负责处理通用的业务流程，如参数校验、日志记录、交易记录保存、异常处理等。这些是每个交易都需要执行的通用逻辑。
 */
@Service
@Slf4j
public class MedicalInsuranceFacade {

    @Autowired
    private MedicalStrategyContext strategyContext;

    @Autowired
    private MedicalTransactionService transactionService;

    @Autowired
    private MedicalLogService logService;

    @Autowired
    private HisRequestValidator hisRequestValidator;

    @Autowired
    private SecurityValidator securityValidator;

    @Autowired
    private RateLimiterService rateLimiterService;
    @Autowired
    private RateLimitManager rateLimitManager;

    /**
     * 统一的医保接口调用入口
     */
    public MedicalResponseVO processMedicalRequest(HisRequestDTO request) {
        String requestId = null;

        try {
            // === 1. 前置通用处理 ===
            // 1.1 限流检查
            if (!rateLimitManager.checkRateLimit(request)) {
                log.warn("请求频率超限 - province: {}, hospital: {}, type: {}",
                        request.getPatientTypeCode(), request.getHospitalCode(), request.getTransactionType());
                return rateLimitManager.buildRateLimitResponse(request);
            }

            // 1.2 安全校验
            SecurityValidationResult securityResult = securityValidator.validate(request);
            if (!securityResult.isValid()) {
                return buildSecurityErrorResponse(securityResult);
            }

            // 1.3 通用参数校验
            ValidationResult validationResult = hisRequestValidator.validate(request);
            if (!validationResult.isValid()) {
                log.warn("参数校验失败 - {},错误数量: {}", JSONArray.toJSONString(validationResult.getErrors()), validationResult.getErrors().size());
                return buildValidationErrorResponseString(request, JSONArray.toJSONString(validationResult.getErrorsString())+JSONArray.toJSONString(validationResult.getErrors()));
            }

            // 1.4 记录请求日志
            requestId = logService.logRequest(request);

            // 1.5 保存交易记录
            transactionService.saveTransaction(request);

            // === 2. 业务处理 ===
            MedicalResponseVO response = strategyContext.execute(request);

            // === 3. 后置通用处理 ===
            // 3.1 更新交易状态
            transactionService.updateTransactionStatus(requestId, response);

            // 3.2 记录响应日志
            logService.logResponse(requestId, response);

            // 3.3 监控指标记录
//            recordMetrics(request, response, requestId);

            return response;

        } catch (MedicalInsuranceException e) {
            // 业务异常处理
//            return handleBusinessException(e, request, requestId);
            return buildSystemErrorResponse(requestId);
        } catch (Exception e) {
            // 系统异常处理
//            return handleSystemException(e, request, requestId);
            return buildSystemErrorResponse(requestId);
        }
    }

    /**
     * 构建业务错误响应
     */
    private MedicalResponseVO buildBusinessErrorResponse(MedicalInsuranceException e, String requestId) {
        MedicalResponseVO response = MedicalResponseVO.fail(e.getCode(), e.getMessage());
        if (requestId != null) {
            response.withExtendInfo("requestId", requestId);
        }
        response.withExtendInfo("errorCode", e.getCode());
        response.withExtendInfo("timestamp", new Date());
        response.withExtendInfo("suggestion", getErrorSuggestion(e.getCode()));
        return response;
    }

    /**
     * 构建系统错误响应
     */
    private MedicalResponseVO buildSystemErrorResponse(String requestId) {
        MedicalResponseVO response = MedicalResponseVO.fail(ErrorCode.SYSTEM_ERROR.getCode(),
                "医保服务暂时不可用，请稍后重试");
        if (requestId != null) {
            response.withExtendInfo("requestId", requestId);
        }
        response.withExtendInfo("errorCode", ErrorCode.SYSTEM_ERROR.getCode());
        response.withExtendInfo("timestamp", new Date());
        response.withExtendInfo("suggestion", "系统异常，请记录错误信息并联系技术支持");
        return response;
    }

    /**
     * 根据错误码提供建议
     */
    private String getErrorSuggestion(String errorCode) {
        if (errorCode.startsWith("BEIJING_")) {
            return "北京医保服务异常，请稍后重试或联系北京医保技术支持";
        } else if (errorCode.startsWith("SHANGHAI_")) {
            return "上海医保服务异常，请稍后重试或联系上海医保技术支持";
        } else if (errorCode.contains("VALIDATION")) {
            return "请检查请求参数格式和必填字段";
        } else if (errorCode.contains("NETWORK") || errorCode.contains("TIMEOUT")) {
            return "网络连接异常，请检查网络配置后重试";
        } else {
            return "系统异常，请记录错误信息并联系技术支持";
        }
    }

    private void validateRequest(HisRequestDTO request) {
        if (StringUtils.isBlank(request.getPatientTypeCode())) {
            throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
                    "患者类别代码不能为空");
        }
        if (StringUtils.isBlank(request.getTransactionType())) {
            throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
                    "交易类型不能为空");
        }
        if (StringUtils.isBlank(request.getOperator())) {
            throw new MedicalInsuranceException(ErrorCode.PARAM_VALIDATION_ERROR.getCode(),
                    "操作人不能为空");
        }
    }

    /**
     * 批量处理
     */
    public List<MedicalResponseVO> batchProcess(List<HisRequestDTO> requests) {
        return requests.parallelStream()
                .map(this::processMedicalRequest)
                .collect(Collectors.toList());
    }

    /**
     * 构建安全错误响应
     */
    private MedicalResponseVO buildSecurityErrorResponse(SecurityValidationResult securityResult) {
        MedicalResponseVO response = MedicalResponseVO.fail(
                securityResult.getErrorCode(),
                securityResult.getErrorMessage()
        );

        response.withExtendInfo("securityCheck", "FAILED");
        response.withExtendInfo("suggestion", securityResult.getSuggestion());
        response.withExtendInfo("timestamp", new Date());

        if (securityResult.getDetails() != null) {
            securityResult.getDetails().forEach(response::addExtendInfo);
        }

        return response;
    }

    /**
     * 构建限流响应
     */
    private MedicalResponseVO buildRateLimitResponse(HisRequestDTO request) {
        return MedicalResponseVO.fail("RATE_LIMIT_EXCEEDED",
                        "请求频率超限，请稍后重试")
                .withExtendInfo("hospitalCode", request.getHospitalCode())
                .withExtendInfo("patientTypeCode", request.getPatientTypeCode())
                .withExtendInfo("suggestion", "请降低请求频率或联系管理员调整限流配置")
                .withExtendInfo("timestamp", new Date());
    }

    /**
     * 构建参数错误响应
     */
    private MedicalResponseVO buildValidationErrorResponse(HisRequestDTO request, String message) {
        log.error("参数校验失败：{}", message);
        return MedicalResponseVO.fail("VALIDATION_ERROR",
                        "参数校验不通过，请检查入参")
                .withExtendInfo("suggestion", message)
                .withExtendInfo("timestamp", new Date());
    }
    /**
     * 构建参数错误响应
     */
    private MedicalResponseVO buildValidationErrorResponseString(HisRequestDTO request, String message) {
        log.error("参数校验失败：{}", message);
        return MedicalResponseVO.fail("VALIDATION_ERROR",
                        "参数校验不通过，请检查入参！"+ message);
    }

}