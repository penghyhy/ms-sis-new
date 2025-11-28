package com.rubikstack.sis.constants;

import com.rubikstack.common.tools.base.IBaseResultCode;

import java.text.MessageFormat;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description Demo响应枚举类（推荐统一配置错误响应码，方便直接定位错误码响应位置）
 * @class DemoResultCode
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 20:53
 */
public enum MsIssResultCode implements IBaseResultCode {

    /**
     * {0}不存在
     */
    NOT_EXIST("DEMO-10001", "{0}不存在！"),
    /**
     * {0}已存在
     */
    IS_EXIST("DEMO-10002", "{0}已存在"),
    /**
     * 重复提交异常（并发异常）
     */
    TRANS_LOCK_DOWN("DEMO-10003", "当前提交正在处理中, 请勿频繁操作!"),
    /**
     * 存在子级不可删除
     */
    DEL_HAS_SONG("DEMO-10004", "删除记录存在在用子级，不可删除！"),
    /**
     * 分页查询单页数量超过最大值
     */
    PAGE_SIZE_ERR("DEMO-10005", "分页查询的分页Size超过最大值[100]！"),
    /**
     * 请输入字典上级编码
     */
    API_DICT_PARENT_MUST_HAS("DEMO-50001", "请输入字典上级编码"),
    /**
     * 无法从根节点开始查询字典信息
     */
    API_DICT_QUERY_ROOT_ERROR("DEMO-50002", "无法从根节点开始查询字典信息"),
    /**
     * 请输入地区地址上级编码
     */
    API_ADDR_PARENT_MUST_HAS("DEMO-50003", "请输入地区地址上级编码"),
    ;

    private final String code;
    private final String message;

    MsIssResultCode(String code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override
    public String code() {
        return this.code;
    }

    @Override
    public String message() {
        return this.message;
    }

    public String formatMsg(String format) {
        return MessageFormat.format(this.message, format);
    }
}

