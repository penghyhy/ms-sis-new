package com.rubikstack.sis;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * @author qiang.w
 * @version release-1.0.0
 * @class PlatformDemoRunApplication.class
 * @department Platform R&D
 * @date 2025/2/28
 * @desc 项目启动类
 */
@Slf4j
@SpringBootApplication
@MapperScan("com.rubikstack.sis.gateway.*.mapper")
@EnableConfigurationProperties
public class MsSisNewRunApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(MsSisNewRunApplication.class, args);
        ConfigurableEnvironment environment = run.getEnvironment();
        String port = environment.getProperty("server.port");
        String application = environment.getProperty("spring.application.name");
        String mysqlUrl = environment.getProperty("spring.datasource.url");
        String redisUrl = environment.getProperty("spring.redis.host") + ":" + environment.getProperty("spring.redis.port");
        log.info("------------------------------------------------------------");
        log.info("[{}]服务启动成功|端口号：{}", application, port);
        log.info("[MySql]连接：{}", mysqlUrl);
        log.info("[Redis]连接：{}", redisUrl);
        log.info("------------------------------------------------------------");
    }
}
