package com.rubikstack.sis.insurance3.common.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.rubikstack.sis.insurance3.common.exception.MedicalInsuranceException;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class SignUtils {
    /**
     * 生成签名
     */
    public static String generateSign(Object request, String secret, String timestamp) {
        try {
            // 1. 对象转JSON
            String json = JsonUtils.toJson(request);

            // 2. 参数排序并拼接
            Map<String, Object> params = JsonUtils.fromJson(json, new TypeReference<Map<String, Object>>() {});
            String sortedParams = sortAndConcat(params);

            // 3. 添加时间戳和密钥
            String signString = sortedParams + "&timestamp=" + timestamp + "&secret=" + secret;

            // 4. MD5加密
            return md5(signString).toUpperCase();
        } catch (Exception e) {
            log.error("生成签名失败", e);
            throw new MedicalInsuranceException("SIGN_GENERATE_ERROR", "签名生成失败");
        }
    }

    /**
     * 生成SHA256签名
     */
    public static String generateSha256Sign(Object request, String secret, String timestamp) {
        try {
            String json = JsonUtils.toJson(request);
            Map<String, Object> params = JsonUtils.fromJson(json, new TypeReference<Map<String, Object>>() {});
            String sortedParams = sortAndConcat(params);

            String signString = sortedParams + "&timestamp=" + timestamp + "&secret=" + secret;

            return sha256(signString).toUpperCase();
        } catch (Exception e) {
            log.error("生成SHA256签名失败", e);
            throw new MedicalInsuranceException("SIGN_GENERATE_ERROR", "SHA256签名生成失败");
        }
    }

    private static String sortAndConcat(Map<String, Object> params) {
        return params.entrySet().stream()
                .filter(entry -> entry.getValue() != null) // 过滤空值
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));
    }

    private static String md5(String input) {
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

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new MedicalInsuranceException("SHA256_ERROR", "SHA256加密失败");
        }
    }

    /**
     * 验证签名
     */
    public static boolean verifySign(Object request, String secret, String timestamp, String sign) {
        String generatedSign = generateSign(request, secret, timestamp);
        return generatedSign.equals(sign);
    }

    /**
     * 验证SHA256签名
     */
    public static boolean verifySha256Sign(Object request, String secret, String timestamp, String sign) {
        String generatedSign = generateSha256Sign(request, secret, timestamp);
        return generatedSign.equals(sign);
    }
}