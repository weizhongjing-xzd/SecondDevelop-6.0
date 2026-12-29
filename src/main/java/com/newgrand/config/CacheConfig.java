package com.newgrand.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO
 * @date 2025/10/19 15:20
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public Cache<String, Object> caffeineCache() {
        return Caffeine.newBuilder()
                // 初始容量
                .initialCapacity(100)
                // 最大容量
                .maximumSize(1000)
                // 写入后过期时间
                .expireAfterWrite(10, TimeUnit.MINUTES)
                // 启用统计
                .recordStats()
                .build();
    }

    /**
     * 配置AccessToken缓存
     * 设置过期时间为30分钟，最大缓存100个条目
     */
    @Bean
    public Cache<String, String> accessToken() {
        return Caffeine.newBuilder()
                .expireAfterWrite(30, TimeUnit.MINUTES) // 30分钟过期
                .maximumSize(100) // 最大缓存100个token
                .build();
    }

}
