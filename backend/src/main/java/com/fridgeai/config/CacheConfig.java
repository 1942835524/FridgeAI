package com.fridgeai.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.fridgeai.agent.model.Message;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    /**
     * 会话消息缓存：最多 200 个会话，30 分钟未访问自动淘汰
     */
    @Bean
    public Cache<String, List<Message>> sessionMessageCache() {
        return Caffeine.newBuilder()
            .maximumSize(200)
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .recordStats()
            .build();
    }
}
