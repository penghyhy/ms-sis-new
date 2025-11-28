package com.rubikstack.sis.config;

import com.rubikstack.common.tools.StringTools;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description XXX用处
 * @class SysParamConfig
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 20:50
 */
@Getter
@Component
@RefreshScope
public class SysParamConfig {

    /**
     * 自定义参数
     */
    @Value("${sys.custom.param}")
    private String param;

    @Value("${iss.page.max.size:200}")
    private int pageMaxSize;

    @Resource
    private ConfigurableApplicationContext context;

    /**
     * 获取配置(支持从上下文进行获取) - 根据key获取参数
     *
     * @param key key
     * @return {@link String}
     */
    public String getProperty(String key) {
        if (StringTools.isEmpty(key)) {
            return "";
        }
        return context.getEnvironment().getProperty(key);
    }
}
