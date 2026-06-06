package com.bilibili;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Bilibili视频平台启动类
 */
@SpringBootApplication(exclude = {
    org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration.class,
    org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
    org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class
})
@MapperScan("com.bilibili.mapper")
public class BilibiliCloneApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(BilibiliCloneApplication.class, args);
    }
}