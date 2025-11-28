package com.rubikstack.sis.insurance3.common.validation;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 参数校验结果
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 校验是否通过
     */
    private boolean valid;

    /**
     * 错误信息列表
     */
    private List<FieldError> errors;
    private String errorsString;

    /**
     * 创建成功的校验结果
     */
    public static ValidationResult success() {
        return ValidationResult.builder()
                .valid(true)
                .errors(new ArrayList<>())
                .build();
    }

    /**
     * 创建失败的校验结果
     */
    public static ValidationResult fail(List<FieldError> errors) {
        return ValidationResult.builder()
                .valid(false)
                .errors(errors != null ? errors : new ArrayList<>())
                .build();
    }

    /**
     * 创建失败的校验结果（单个错误）
     */
    public static ValidationResult fail(String field, String message) {
        List<FieldError> errors = new ArrayList<>();
        errors.add(new FieldError(field, message));
        return fail(errors);
    }

    /**
     * 添加错误信息
     */
    public void addError(String field, String message) {
        if (errors == null) {
            errors = new ArrayList<>();
        }
        errors.add(new FieldError(field, message));
        this.valid = false;
    }
    /**
     * 添加错误信息string
     */
    public void addErrorToString(String field, String message) {
        if (errorsString == null) {
            errorsString = "";
        }
        errorsString += field+":"+message+";";
        this.valid = false;
    }

    /**
     * 添加错误信息
     */
    public void addError(FieldError error) {
        if (errors == null) {
            errors = new ArrayList<>();
        }
        errors.add(error);
        this.valid = false;
    }

    /**
     * 合并另一个校验结果
     */
    public void merge(ValidationResult other) {
        if (other != null && other.hasErrors()) {
            if (errors == null) {
                errors = new ArrayList<>();
            }
            errors.addAll(other.getErrors());
            this.valid = false;
        }
    }

    /**
     * 判断是否有错误
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * 获取错误数量
     */
    public int getErrorCount() {
        return errors != null ? errors.size() : 0;
    }

    /**
     * 获取所有错误信息的字符串表示
     */
    public String getErrorMessages() {
        if (!hasErrors()) {
            return "";
        }
        return errors.stream()
                .map(FieldError::toString)
                .collect(Collectors.joining("; "));
    }

    /**
     * 获取指定字段的错误信息
     */
    public List<String> getFieldErrors(String field) {
        if (!hasErrors()) {
            return new ArrayList<>();
        }
        return errors.stream()
                .filter(error -> field.equals(error.getField()))
                .map(FieldError::getMessage)
                .collect(Collectors.toList());
    }

    /**
     * 判断指定字段是否有错误
     */
    public boolean hasFieldError(String field) {
        if (!hasErrors()) {
            return false;
        }
        return errors.stream()
                .anyMatch(error -> field.equals(error.getField()));
    }

    /**
     * 清空所有错误
     */
    public void clearErrors() {
        if (errors != null) {
            errors.clear();
        }
        this.valid = true;
    }

    /**
     * 字段错误信息
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 字段名称
         */
        private String field;

        /**
         * 错误信息
         */
        private String message;

        /**
         * 错误码（可选）
         */
        private String code;

        /**
         * 错误级别（可选）
         */
        private ErrorLevel level;

        /**
         * 建议解决方案（可选）
         */
        private String suggestion;

        public FieldError(String field, String message) {
            this.field = field;
            this.message = message;
        }

        public FieldError(String field, String message, String code) {
            this.field = field;
            this.message = message;
            this.code = code;
            this.level = ErrorLevel.ERROR;
        }

        public FieldError(String field, String message, ErrorLevel level) {
            this.field = field;
            this.message = message;
            this.level = level;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            if (field != null) {
                sb.append(field).append(": ");
            }
            sb.append(message);
            if (code != null) {
                sb.append(" [").append(code).append("]");
            }
            return sb.toString();
        }
    }

    /**
     * 错误级别枚举
     */
    public enum ErrorLevel {
        /**
         * 警告 - 可以继续处理
         */
        WARN,

        /**
         * 错误 - 需要修复才能继续
         */
        ERROR,

        /**
         * 致命错误 - 无法继续处理
         */
        FATAL
    }
}