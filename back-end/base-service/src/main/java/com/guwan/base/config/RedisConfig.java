package com.guwan.base.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Redis 认证增强配置。
 *
 * <p>连接由 spring.data.redis.* 自动配置（占位值见 application.yml）。
 * StringRedisTemplate 由 Spring Boot 自动提供，这里仅负责绑定 puzhi.auth.* 策略属性。
 */
@Configuration
@EnableConfigurationProperties({AuthSecurityProperties.class, AliyunSmsProperties.class})
public class RedisConfig {
}
