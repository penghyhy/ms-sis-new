package com.rubikstack.sis.insurance3.common.validation;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;

/**
 * 校验工具类
 */
@Slf4j
public class ValidationUtils {

    // 常用正则表达式
    private static final Pattern ID_CARD_PATTERN = Pattern.compile("^[1-9]\\d{5}(18|19|20)\\d{2}((0[1-9])|(1[0-2]))(([0-2][1-9])|10|20|30|31)\\d{3}[0-9Xx]$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern CHINESE_NAME_PATTERN = Pattern.compile("^[\\u4e00-\\u9fa5]{2,20}$");
    private static final Pattern MEDICAL_ITEM_CODE_PATTERN = Pattern.compile("^[A-Za-z0-9]{1,50}$");

    /**
     * 校验身份证号
     */
    public static boolean isValidIdCard(String idCard) {
        if (StringUtils.isBlank(idCard)) {
            return false;
        }
        return ID_CARD_PATTERN.matcher(idCard).matches();
    }

    /**
     * 校验手机号
     */
    public static boolean isValidPhone(String phone) {
        if (StringUtils.isBlank(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 校验邮箱
     */
    public static boolean isValidEmail(String email) {
        if (StringUtils.isBlank(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 校验中文姓名
     */
    public static boolean isValidChineseName(String name) {
        if (StringUtils.isBlank(name)) {
            return false;
        }
        return CHINESE_NAME_PATTERN.matcher(name).matches();
    }

    /**
     * 校验医疗项目编码
     */
    public static boolean isValidMedicalItemCode(String itemCode) {
        if (StringUtils.isBlank(itemCode)) {
            return false;
        }
        return MEDICAL_ITEM_CODE_PATTERN.matcher(itemCode).matches();
    }

    /**
     * 校验金额（大于0）
     */
    public static boolean isValidAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * 校验金额范围
     */
    public static boolean isAmountInRange(BigDecimal amount, BigDecimal min, BigDecimal max) {
        if (amount == null) {
            return false;
        }
        boolean valid = true;
        if (min != null) {
            valid = amount.compareTo(min) >= 0;
        }
        if (valid && max != null) {
            valid = amount.compareTo(max) <= 0;
        }
        return valid;
    }

    /**
     * 校验日期格式
     */
    public static boolean isValidDate(String dateStr, String pattern) {
        if (StringUtils.isBlank(dateStr)) {
            return false;
        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
            sdf.setLenient(false); // 严格模式
            sdf.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * 校验日期范围
     */
    public static boolean isDateInRange(Date date, Date startDate, Date endDate) {
        if (date == null) {
            return false;
        }
        boolean valid = true;
        if (startDate != null) {
            valid = !date.before(startDate);
        }
        if (valid && endDate != null) {
            valid = !date.after(endDate);
        }
        return valid;
    }

    /**
     * 校验字符串长度
     */
    public static boolean isLengthInRange(String str, Integer min, Integer max) {
        if (str == null) {
            return min == null || min <= 0;
        }
        int length = str.length();
        boolean valid = true;
        if (min != null) {
            valid = length >= min;
        }
        if (valid && max != null) {
            valid = length <= max;
        }
        return valid;
    }

    /**
     * 校验整数范围
     */
    public static boolean isIntegerInRange(Integer value, Integer min, Integer max) {
        if (value == null) {
            return false;
        }
        boolean valid = true;
        if (min != null) {
            valid = value >= min;
        }
        if (valid && max != null) {
            valid = value <= max;
        }
        return valid;
    }

    /**
     * 添加非空校验错误
     */
    public static void validateRequired(ValidationResult result, String field, Object value, String fieldName) {
        if (value == null || (value instanceof String && StringUtils.isBlank((String) value))) {
            result.addError(field, fieldName + "不能为空");
        }
    }   /**
     * 添加非空校验错误
     */
    public static void validateRequiredString(ValidationResult result, String field, Object value, String fieldName) {
        if (value == null || (value instanceof String && StringUtils.isBlank((String) value))) {
            result.addErrorToString(field, fieldName + "不能为空");
        }
    }

    /**
     * 添加长度校验错误
     */
    public static void validateLength(ValidationResult result, String field, String value,
                                      Integer min, Integer max, String fieldName) {
        if (value != null && !isLengthInRange(value, min, max)) {
            String message = fieldName;
            if (min != null && max != null) {
                message += "长度必须在" + min + "到" + max + "位之间";
            } else if (min != null) {
                message += "长度不能少于" + min + "位";
            } else if (max != null) {
                message += "长度不能超过" + max + "位";
            }
            result.addError(field, message);
        }
    }

    /**
     * 添加金额校验错误
     */
    public static void validateAmount(ValidationResult result, String field, BigDecimal amount,
                                      String fieldName, BigDecimal min, BigDecimal max) {
        if (amount != null) {
            if (!isAmountInRange(amount, min, max)) {
                String message = fieldName;
                if (min != null && max != null) {
                    message += "必须在" + min + "到" + max + "之间";
                } else if (min != null) {
                    message += "不能小于" + min;
                } else if (max != null) {
                    message += "不能大于" + max;
                }
                result.addError(field, message);
            }
        }
    }

    /**
     * 添加格式校验错误
     */
    public static void validateFormat(ValidationResult result, String field, String value,
                                      Pattern pattern, String fieldName, String formatDesc) {
        if (value != null && !pattern.matcher(value).matches()) {
            result.addError(field, fieldName + "格式不正确，应为" + formatDesc);
        }
    }
}
