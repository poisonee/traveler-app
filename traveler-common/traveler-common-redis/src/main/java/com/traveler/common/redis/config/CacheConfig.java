package com.traveler.common.redis.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 缓存配置
 */
@Configuration
@EnableCaching
@ConditionalOnClass(RedisConnectionFactory.class)
public class CacheConfig {

    /**
     * 本地缓存配置
     */
    @Bean
    public Caffeine<Object, Object> caffeineConfig() {
        return Caffeine.newBuilder()
                .initialCapacity(100)
                .maximumSize(1000)
                .expireAfterWrite(10, java.util.concurrent.TimeUnit.MINUTES);
    }

    /**
     * 本地缓存管理器
     */
    @Bean
    public CacheManager localCacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(caffeineConfig());
        return cacheManager;
    }

    /**
     * Redis缓存配置
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofHours(1))
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()));

        // 自定义缓存配置
        Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();

        // 用户信息缓存 5分钟
        cacheConfigurations.put("user:", defaultConfig.entryTtl(Duration.ofMinutes(5)));

        // 景区信息缓存 1小时
        cacheConfigurations.put("scenic:", defaultConfig.entryTtl(Duration.ofHours(1)));

        // 路线推荐缓存 30分钟
        cacheConfigurations.put("route:", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 热门数据缓存 2小时
        cacheConfigurations.put("hot:", defaultConfig.entryTtl(Duration.ofHours(2)));

        // 验证码缓存 1分钟
        cacheConfigurations.put("verify:", defaultConfig.entryTtl(Duration.ofMinutes(1)));

        // 收藏数据缓存 30分钟
        cacheConfigurations.put("favorite:", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        // 点赞数据缓存 30分钟
        cacheConfigurations.put("like:", defaultConfig.entryTtl(Duration.ofMinutes(30)));

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(cacheConfigurations)
                .build();
    }
}