package com.rubikstack.sis.config;

import com.rubikstack.redis.AbstractRedisTemplateImpl;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * @author qiang.w
 * @version 0.1.0
 * @description RedisTemplate
 * @class SysRedisTemplate
 * @department 平台研发部
 * @company 华卓科技
 * @date 2025-03-02 20:52
 */
@Component
public class SysRedisTemplate extends AbstractRedisTemplateImpl {

    public SysRedisTemplate(StringRedisTemplate stringRedisTemplate,
                            RedisTemplate<String, Object> redisTemplate) {
        super(stringRedisTemplate, redisTemplate);
    }

    // 可自定义 Redis从基础方法
}
