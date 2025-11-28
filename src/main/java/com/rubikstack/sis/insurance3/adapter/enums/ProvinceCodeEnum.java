package com.rubikstack.sis.insurance3.adapter.enums;

public enum ProvinceCodeEnum {

    BEIJING("110000", "北京市"),
    SHANGHAI("310000", "上海市"),
    GUANGDONG("440000", "广东省"),
    ZHEJIANG("330000", "浙江省"),
    JIANGSU("320000", "江苏省");

    private final String code;
    private final String name;

    ProvinceCodeEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public static ProvinceCodeEnum getByCode(String code) {
        for (ProvinceCodeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    // getters...
    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}