package com.rubikstack.sis.insurance3.common.security.impl;

import com.rubikstack.sis.insurance3.adapter.config.HospitalSecurityConfig;
//import com.rubikstack.sis.insurance3.adapter.config.SecurityProperties;
import com.rubikstack.sis.insurance3.adapter.config.SecurityProperties;
import com.rubikstack.sis.insurance3.adapter.domain.dto.HisRequestDTO;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import com.rubikstack.sis.insurance3.common.security.SecurityValidationResult;
import com.rubikstack.sis.insurance3.common.security.SecurityValidator;
import com.rubikstack.sis.insurance3.common.util.JsonUtils;
import com.rubikstack.sis.insurance3.infrastructure.cache.MedicalCacheService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DefaultSecurityValidator implements SecurityValidator {

    @Autowired
    private MedicalCacheService cacheService;

    @Autowired
    private HospitalSecurityConfig hospitalSecurityConfig;

    @Autowired
    private SecurityProperties securityProperties;

    @Value("${security.ip-whitelist.enabled:true}")
    private boolean ipWhitelistEnabled;

    @Value("${security.signature.enabled:false}")
    private boolean signatureEnabled;

    private static final String HOSPITAL_CACHE_PREFIX = "security:hospital:";
    private static final String IP_WHITELIST_CACHE_PREFIX = "security:ip:whitelist:";
    private static final String REQUEST_SIGNATURE_CACHE_PREFIX = "security:signature:";

    @Override
    public SecurityValidationResult validate(HisRequestDTO request) {
        List<SecurityValidationResult> results = new ArrayList<>();

        // 执行所有安全校验
        results.add(validateSignature(request));
        results.add(validateIpWhitelist(request));
        results.add(validateHospitalPermission(request));
        results.add(validateInterfacePermission(request));
        results.add(validateDataSecurity(request));

        // 检查是否有校验失败
        for (SecurityValidationResult result : results) {
            if (!result.isValid()) {
                log.warn("安全校验失败 - hospital: {}, error: {}",
                        request.getHospitalCode(), result.getErrorMessage());
                return result;
            }
        }

        return SecurityValidationResult.success();
    }

    @Override
    public SecurityValidationResult quickValidate(HisRequestDTO request) {
        // 快速校验只检查关键安全项
        SecurityValidationResult signatureResult = validateSignature(request);
        if (!signatureResult.isValid()) {
            return signatureResult;
        }

        SecurityValidationResult hospitalResult = validateHospitalPermission(request);
        if (!hospitalResult.isValid()) {
            return hospitalResult;
        }

        return SecurityValidationResult.success();
    }

    @Override
    public SecurityValidationResult validateSignature(HisRequestDTO request) {
        if (!signatureEnabled) {
            return SecurityValidationResult.success();
        }

        try {
            String hospitalCode = request.getHospitalCode();
            String requestSignature = MapUtils.getString(request.getExtendParam(), "signature");
            String timestamp = MapUtils.getString(request.getExtendParam(), "timestamp");
            String nonce = MapUtils.getString(request.getExtendParam(), "nonce");

            // 检查必要参数
            if (StringUtils.isBlank(requestSignature)) {
                return SecurityValidationResult.fail("SIGNATURE_MISSING", "请求签名不能为空");
            }

            if (StringUtils.isBlank(timestamp)) {
                return SecurityValidationResult.fail("TIMESTAMP_MISSING", "时间戳不能为空");
            }

            // 检查时间戳有效性（防止重放攻击）
            SecurityValidationResult timestampResult = validateTimestamp(timestamp);
            if (!timestampResult.isValid()) {
                return timestampResult;
            }

            // 检查随机数（防止重放攻击）
            SecurityValidationResult nonceResult = validateNonce(nonce, hospitalCode);
            if (!nonceResult.isValid()) {
                return nonceResult;
            }

            // 获取医院密钥
            String hospitalSecret = getHospitalSecret(hospitalCode);
            if (StringUtils.isBlank(hospitalSecret)) {
                return SecurityValidationResult.fail("HOSPITAL_SECRET_NOT_FOUND",
                        "未找到医院密钥配置");
            }

            // 生成签名
            String generatedSignature = generateSignature(request, hospitalSecret, timestamp, nonce);

            // 验证签名
            if (!generatedSignature.equalsIgnoreCase(requestSignature)) {
                log.warn("签名验证失败 - hospital: {}, expected: {}, actual: {}",
                        hospitalCode, generatedSignature, requestSignature);
                return SecurityValidationResult.fail("SIGNATURE_INVALID", "签名验证失败");
            }

            SecurityValidationResult success = SecurityValidationResult.success();
            success.addDetail("signatureMethod", "MD5");
            success.addDetail("timestamp", timestamp);
            return success;

        } catch (Exception e) {
            log.error("签名校验异常", e);
            return SecurityValidationResult.fail("SIGNATURE_VALIDATION_ERROR",
                    "签名校验异常: " + e.getMessage());
        }
    }

    @Override
    public SecurityValidationResult validateIpWhitelist(HisRequestDTO request) {
        if (!ipWhitelistEnabled) {
            return SecurityValidationResult.success();
        }

        try {
            String hospitalCode = request.getHospitalCode();
            String clientIp = MapUtils.getString(request.getExtendParam(), "clientIp");

            if (StringUtils.isBlank(clientIp)) {
                // 如果没有提供客户端IP，尝试从请求头中获取
                clientIp = getClientIpFromRequest();
            }

            if (StringUtils.isBlank(clientIp)) {
                return SecurityValidationResult.fail("CLIENT_IP_MISSING", "客户端IP不能为空");
            }

            // 获取医院IP白名单
            Set<String> whitelist = getIpWhitelist(hospitalCode);

            // 如果白名单为空，允许所有IP访问
            if (whitelist == null || whitelist.isEmpty()) {
                SecurityValidationResult success = SecurityValidationResult.success();
                success.addDetail("ipWhitelistEnabled", false);
                return success;
            }

            // 检查IP是否在白名单中
            if (!isIpInWhitelist(clientIp, whitelist)) {
                log.warn("IP白名单校验失败 - hospital: {}, ip: {}, whitelist: {}",
                        hospitalCode, clientIp, whitelist);
                return SecurityValidationResult.fail("IP_NOT_IN_WHITELIST",
                        "客户端IP不在白名单中: " + clientIp);
            }

            SecurityValidationResult success = SecurityValidationResult.success();
            success.addDetail("clientIp", clientIp);
            success.addDetail("ipWhitelistEnabled", true);
            return success;

        } catch (Exception e) {
            log.error("IP白名单校验异常", e);
            return SecurityValidationResult.fail("IP_WHITELIST_VALIDATION_ERROR",
                    "IP白名单校验异常: " + e.getMessage());
        }
    }

    @Override
    public SecurityValidationResult validateHospitalPermission(HisRequestDTO request) {
        try {
            String hospitalCode = request.getHospitalCode();

            if (StringUtils.isBlank(hospitalCode)) {
                return SecurityValidationResult.fail("HOSPITAL_CODE_MISSING", "医院编码不能为空");
            }

            // 检查医院是否存在且启用
            HospitalSecurityConfig.HospitalConfig hospitalConfig =
                    hospitalSecurityConfig.getHospitalConfig(hospitalCode);

            if (hospitalConfig == null) {
                return SecurityValidationResult.fail("HOSPITAL_NOT_FOUND",
                        "医院配置不存在: " + hospitalCode);
            }

            if (!hospitalConfig.isEnabled()) {
                return SecurityValidationResult.fail("HOSPITAL_DISABLED",
                        "医院服务已禁用: " + hospitalCode);
            }

            // 检查医院服务有效期
            if (hospitalConfig.getExpireTime() != null &&
                    hospitalConfig.getExpireTime().isBefore(LocalDateTime.now())) {
                return SecurityValidationResult.fail("HOSPITAL_SERVICE_EXPIRED",
                        "医院服务已过期: " + hospitalCode);
            }

            SecurityValidationResult success = SecurityValidationResult.success();
            success.addDetail("hospitalName", hospitalConfig.getHospitalName());
            success.addDetail("hospitalEnabled", hospitalConfig.isEnabled());
            success.addDetail("serviceExpireTime", hospitalConfig.getExpireTime());
            return success;

        } catch (Exception e) {
            log.error("医院权限校验异常", e);
            return SecurityValidationResult.fail("HOSPITAL_PERMISSION_VALIDATION_ERROR",
                    "医院权限校验异常: " + e.getMessage());
        }
    }

    @Override
    public SecurityValidationResult validateInterfacePermission(HisRequestDTO request) {
        try {
            String hospitalCode = request.getHospitalCode();
            String transactionType = request.getTransactionType();

            // 获取医院接口权限配置
            HospitalSecurityConfig.HospitalConfig hospitalConfig =
                    hospitalSecurityConfig.getHospitalConfig(hospitalCode);

            if (hospitalConfig == null) {
                return SecurityValidationResult.fail("HOSPITAL_CONFIG_NOT_FOUND",
                        "医院配置不存在");
            }

            // 检查接口权限
            Set<String> allowedInterfaces = hospitalConfig.getAllowedInterfaces();
            if (allowedInterfaces != null && !allowedInterfaces.isEmpty() &&
                    !allowedInterfaces.contains(transactionType)) {
                return SecurityValidationResult.fail("INTERFACE_PERMISSION_DENIED",
                        "医院无此接口访问权限: " + transactionType);
            }

            // 检查接口调用频率限制
            SecurityValidationResult rateLimitResult = validateInterfaceRateLimit(hospitalCode, transactionType);
            if (!rateLimitResult.isValid()) {
                return rateLimitResult;
            }

            SecurityValidationResult success = SecurityValidationResult.success();
            success.addDetail("allowedInterfaces", allowedInterfaces);
            success.addDetail("transactionType", transactionType);
            return success;

        } catch (Exception e) {
            log.error("接口权限校验异常", e);
            return SecurityValidationResult.fail("INTERFACE_PERMISSION_VALIDATION_ERROR",
                    "接口权限校验异常: " + e.getMessage());
        }
    }

    @Override
    public SecurityValidationResult validateDataSecurity(HisRequestDTO request) {
        try {
            List<String> securityIssues = new ArrayList<>();

            // 检查敏感数据
            checkSensitiveData(request, securityIssues);

            // 检查数据格式
            checkDataFormat(request, securityIssues);

            // 检查数据大小
            checkDataSize(request, securityIssues);

            if (!securityIssues.isEmpty()) {
                String errorMessage = "数据安全问题: " + String.join("; ", securityIssues);
                return SecurityValidationResult.fail("DATA_SECURITY_ISSUES", errorMessage,
                        "请检查请求数据格式和内容");
            }

            SecurityValidationResult success = SecurityValidationResult.success();
            success.addDetail("securityChecks", securityIssues.size());
            return success;

        } catch (Exception e) {
            log.error("数据安全校验异常", e);
            return SecurityValidationResult.fail("DATA_SECURITY_VALIDATION_ERROR",
                    "数据安全校验异常: " + e.getMessage());
        }
    }

    // ========== 私有方法 ==========

    /**
     * 验证时间戳
     */
    private SecurityValidationResult validateTimestamp(String timestamp) {
        try {
            long requestTime = Long.parseLong(timestamp);
            long currentTime = System.currentTimeMillis();
            long timeDiff = Math.abs(currentTime - requestTime);

            // 允许的时间偏差（5分钟）
            long maxTimeDiff = 5 * 60 * 1000L;

            if (timeDiff > maxTimeDiff) {
                return SecurityValidationResult.fail("TIMESTAMP_EXPIRED",
                        "请求已过期，时间戳偏差过大: " + timeDiff + "ms");
            }

            return SecurityValidationResult.success();
        } catch (NumberFormatException e) {
            return SecurityValidationResult.fail("TIMESTAMP_INVALID", "时间戳格式不正确");
        }
    }

    /**
     * 验证随机数
     */
    private SecurityValidationResult validateNonce(String nonce, String hospitalCode) {
        if (StringUtils.isBlank(nonce)) {
            return SecurityValidationResult.success(); // 非必需参数
        }

        // 检查随机数是否已使用（防止重放攻击）
        String nonceKey = REQUEST_SIGNATURE_CACHE_PREFIX + hospitalCode + ":" + nonce;
        if (cacheService.exists(nonceKey)) {
            return SecurityValidationResult.fail("NONCE_REUSED", "随机数已使用，请勿重复请求");
        }

        // 缓存随机数，有效期5分钟
        cacheService.cacheInterfaceResult(nonceKey, "USED", 5 * 60 * 1000L);

        return SecurityValidationResult.success();
    }

    /**
     * 生成签名
     */
    private String generateSignature(HisRequestDTO request, String secret, String timestamp, String nonce) {
        try {
            // 构建签名字符串
            Map<String, Object> signParams = new LinkedHashMap<>();
            signParams.put("hospitalCode", request.getHospitalCode());
            signParams.put("hisOrderNo", request.getHisOrderNo());
            signParams.put("patientId", request.getPatientId());
            signParams.put("totalAmount", request.getTotalAmount());
            signParams.put("timestamp", timestamp);

            if (StringUtils.isNotBlank(nonce)) {
                signParams.put("nonce", nonce);
            }

            // 排序并拼接参数
            String signString = signParams.entrySet().stream()
                    .map(entry -> entry.getKey() + "=" + entry.getValue())
                    .collect(Collectors.joining("&"));

            // 添加密钥
            signString += "&secret=" + secret;

            // MD5加密
            return md5(signString).toUpperCase();
        } catch (Exception e) {
            log.error("生成签名失败", e);
            throw new MedicalInsuranceException("SIGNATURE_GENERATION_ERROR", "生成签名失败");
        }
    }

    /**
     * 获取医院密钥
     */
    private String getHospitalSecret(String hospitalCode) {
        // 先从缓存获取
        String cacheKey = HOSPITAL_CACHE_PREFIX + hospitalCode;
        String secret = cacheService.getInterfaceResult(cacheKey, String.class);

        if (secret != null) {
            return secret;
        }

        // 从配置获取
        HospitalSecurityConfig.HospitalConfig hospitalConfig =
                hospitalSecurityConfig.getHospitalConfig(hospitalCode);

        if (hospitalConfig != null) {
            secret = hospitalConfig.getSecret();
            // 缓存密钥（不缓存太长时间）
            if (secret != null) {
                cacheService.cacheInterfaceResult(cacheKey, secret, 10 * 60 * 1000L); // 10分钟
            }
        }

        return secret;
    }

    /**
     * 获取IP白名单
     */
    private Set<String> getIpWhitelist(String hospitalCode) {
        // 先从缓存获取
        String cacheKey = IP_WHITELIST_CACHE_PREFIX + hospitalCode;
        Set<String> whitelist = cacheService.getInterfaceResult(cacheKey, Set.class);

        if (whitelist != null) {
            return whitelist;
        }

        // 从配置获取
        HospitalSecurityConfig.HospitalConfig hospitalConfig =
                hospitalSecurityConfig.getHospitalConfig(hospitalCode);

        if (hospitalConfig != null) {
            whitelist = hospitalConfig.getIpWhitelist();
            // 缓存白名单
            if (whitelist != null) {
                cacheService.cacheInterfaceResult(cacheKey, whitelist, 30 * 60 * 1000L); // 30分钟
            }
        }

        return whitelist;
    }

    /**
     * 检查IP是否在白名单中
     */
    private boolean isIpInWhitelist(String ip, Set<String> whitelist) {
        for (String whiteIp : whitelist) {
            if (isIpMatch(ip, whiteIp)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查IP匹配（支持通配符和CIDR）
     */
    private boolean isIpMatch(String ip, String pattern) {
        if (ip.equals(pattern)) {
            return true;
        }

        // 处理通配符
        if (pattern.contains("*")) {
            String regex = pattern.replace(".", "\\.").replace("*", ".*");
            return ip.matches(regex);
        }

        // 处理CIDR
//        if (pattern.contains("/")) {
//            try {
//                SubnetUtils utils = new SubnetUtils(pattern);
//                return utils.getInfo().isInRange(ip);
//            } catch (Exception e) {
//                log.warn("CIDR格式解析失败: {}", pattern);
//                return false;
//            }
//        }

        return false;
    }

    /**
     * 验证接口调用频率限制
     */
    private SecurityValidationResult validateInterfaceRateLimit(String hospitalCode, String transactionType) {
        String rateLimitKey = "rate_limit:" + hospitalCode + ":" + transactionType;

        // 获取医院接口频率限制配置
        HospitalSecurityConfig.HospitalConfig hospitalConfig =
                hospitalSecurityConfig.getHospitalConfig(hospitalCode);

        if (hospitalConfig != null) {
            int maxRequests = hospitalConfig.getMaxRequestsPerMinute();
            if (maxRequests > 0) {
                long currentCount = cacheService.incrementCounter(rateLimitKey);

                // 如果是第一次请求，设置过期时间
                if (currentCount == 1) {
                    cacheService.setExpire(rateLimitKey, 60 * 1000L); // 1分钟
                }

                if (currentCount > maxRequests) {
                    return SecurityValidationResult.fail("RATE_LIMIT_EXCEEDED",
                            "接口调用频率超限，请稍后重试");
                }
            }
        }

        return SecurityValidationResult.success();
    }

    /**
     * 检查敏感数据
     */
    private void checkSensitiveData(HisRequestDTO request, List<String> issues) {
        // 检查患者身份证号是否脱敏
        String patientId = request.getPatientId();
        if (StringUtils.isNotBlank(patientId) && patientId.length() == 18) {
            // 身份证号应该脱敏处理
            if (!patientId.matches("^\\d{6}\\*{8}\\d{4}$")) {
                issues.add("患者身份证号未脱敏");
            }
        }

        // 检查患者姓名是否包含特殊字符
        String patientName = request.getPatientName();
        if (StringUtils.isNotBlank(patientName) && !patientName.matches("^[\\u4e00-\\u9fa5]{2,20}$")) {
            issues.add("患者姓名格式不正确");
        }

        // 检查金额范围
        if (request.getTotalAmount() != null &&
                request.getTotalAmount().compareTo(new BigDecimal("1000000")) > 0) {
            issues.add("交易金额过大，需要额外审核");
        }
    }

    /**
     * 检查数据格式
     */
    private void checkDataFormat(HisRequestDTO request, List<String> issues) {
        // 检查医院编码格式
        String hospitalCode = request.getHospitalCode();
        if (StringUtils.isNotBlank(hospitalCode) && !hospitalCode.matches("^[A-Z0-9]{6,20}$")) {
            issues.add("医院编码格式不正确");
        }

        // 检查HIS订单号格式
//        String hisOrderNo = request.getHisOrderNo();
//        if (StringUtils.isNotBlank(hisOrderNo) && hisOrderNo.length() > 64) {
//            issues.add("HIS订单号长度超限");
//        }

         // 检查扩展参数
        if (request.getExtendParam() != null) {
            for (Map.Entry<String, Object> entry : request.getExtendParam().entrySet()) {
                if (entry.getValue() instanceof String) {
                    String value = (String) entry.getValue();
                    if (value.length() > 1000) {
                        issues.add("扩展参数值过长: " + entry.getKey());
                    }
                }
            }
        }
    }

    /**
     * 检查数据大小
     */
    private void checkDataSize(HisRequestDTO request, List<String> issues) {
        // 检查医疗项目数量
        if (request.getMedicalItems() != null && request.getMedicalItems().size() > 1000) {
            issues.add("医疗项目数量超限");
        }

        // 检查总数据大小（粗略估计）
        try {
            String json = JsonUtils.toJson(request);
            if (json != null && json.length() > 1024 * 1024) { // 1MB
                issues.add("请求数据大小超限");
            }
        } catch (Exception e) {
            log.warn("计算请求数据大小失败", e);
        }
    }

    /**
     * 从请求中获取客户端IP
     */
    private String getClientIpFromRequest() {
        // 在实际应用中，这里应该从HttpServletRequest中获取
        // 这里返回一个模拟值
        return "192.168.1.100";
    }

    /**
     * MD5加密
     */
    private String md5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new MedicalInsuranceException("MD5_ERROR", "MD5加密失败");
        }
    }
}
