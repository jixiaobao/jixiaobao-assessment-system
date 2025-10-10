package com.ruoyi.saas.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.ruoyi.saas.context.TenantContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 严格多租户缓存配置类
 * 确保不同租户的缓存数据严格隔离
 */
@Configuration
@ConditionalOnProperty(name = "saas.multi-tenant.enabled", havingValue = "true")
public class StrictMultiTenantCacheConfig {
    
    /**
     * 配置多租户缓存管理器
     * 不修改原缓存逻辑，而是通过租户前缀实现隔离
     */
    @Bean("multiTenantCacheManager")
    public CacheManager multiTenantCacheManager(RedisConnectionFactory factory) {
        // 基础配置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofHours(2))
            .computePrefixWith(new TenantAwareCacheKeyPrefix())
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()));
        
        return RedisCacheManager.builder(factory)
                .cacheDefaults(defaultConfig)
                .withInitialCacheConfigurations(createCacheConfigurations())
                .withCacheConfiguration("system_*", RedisCacheConfiguration.defaultCacheConfig()
                    .computePrefixWith(new TenantAwareCacheKeyPrefix()))
                .build();
    }
    
    /**
     * 创建不同缓存的配置，设置各自的过期时间
     */
    private Map<String, RedisCacheConfiguration> createCacheConfigurations() {
        Map<String, RedisCacheConfiguration> configMap = new HashMap<>();
        
        // 租户配置缓存 - 长时间缓存
        configMap.put("tenant_config", 
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofDays(1)));
        
        // 用户权限缓存 - 中等时间缓存
        configMap.put("user_permissions",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofMinutes(30)));
                
        // 字典缓存（需要租户隔离）- 短时间缓存
        configMap.put("dict",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofHours(1)));
                
        // 系统参数缓存 - 较长时间缓存
        configMap.put("system_params",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofHours(6)));
                
        // 用户会话缓存 - 会话级缓存
        configMap.put("user_session",
            RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(new TenantAwareCacheKeyPrefix())
                .entryTtl(Duration.ofMinutes(30)));
                
        return configMap;
    }
    
    /**
     * 租户感知的缓存键前缀生成器
     * 确保每个缓存键都包含租户ID，实现严格隔离
     */
    public static class TenantAwareCacheKeyPrefix implements org.springframework.data.redis.cache.CacheKeyPrefix {
        @Override
        public String compute(String cacheName) {
            // 使用TenantContextHolder获取当前租户ID
            String tenantId = TenantContextHolder.getTenantId();
            String prefix = tenantId != null && !tenantId.isEmpty() ? tenantId : "system";
            return "saas:" + prefix + ":" + cacheName + ":";
        }
    }
    
    /**
     * 租户缓存清理服务
     * 提供安全的租户缓存清理功能，不影响其他租户
     */
    @Component
    public static class TenantCacheManager {
        
        @Autowired
        private RedisTemplate<String, Object> redisTemplate;
        
        /**
         * 清除指定租户的所有缓存
         * @param tenantId 租户ID
         * @return 清理的缓存键数量
         */
        public int clearTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return 0;
            }
            
            // 使用SCAN命令安全地扫描并删除租户缓存
            String pattern = "saas:" + tenantId + ":*";
            Set<String> keys = scanKeys(pattern);
            
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
                return keys.size();
            }
            return 0;
        }
        
        /**
         * 清除指定租户的特定缓存
         * @param tenantId 租户ID
         * @param cacheName 缓存名称
         * @return 清理的缓存键数量
         */
        public int clearTenantCache(String tenantId, String cacheName) {
            if (tenantId == null || tenantId.isEmpty() || cacheName == null) {
                return 0;
            }
            
            String pattern = "saas:" + tenantId + ":" + cacheName + ":*";
            Set<String> keys = scanKeys(pattern);
            
            if (!keys.isEmpty()) {
                redisTemplate.delete(keys);
                return keys.size();
            }
            return 0;
        }
        
        /**
         * 检查指定租户是否有缓存数据
         * @param tenantId 租户ID
         * @return 是否存在缓存
         */
        public boolean hasTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return false;
            }
            
            String pattern = "saas:" + tenantId + ":*";
            Set<String> keys = scanKeys(pattern);
            return !keys.isEmpty();
        }
        
        /**
         * 获取指定租户的缓存大小
         * @param tenantId 租户ID
         * @return 缓存键数量
         */
        public int getTenantCacheSize(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return 0;
            }
            
            String pattern = "saas:" + tenantId + ":*";
            Set<String> keys = scanKeys(pattern);
            return keys.size();
        }
        
        /**
         * 安全地扫描Redis键
         * 使用SCAN命令避免阻塞Redis服务器
         * @param pattern 键模式
         * @return 匹配的键集合
         */
        private Set<String> scanKeys(String pattern) {
            Set<String> keys = new HashSet<>();
            try {
                // 使用明确的RedisCallback类型
                Set<String> resultKeys = redisTemplate.execute((RedisCallback<Set<String>>) connection -> {
                    Set<String> tempKeys = new HashSet<>();
                    try (org.springframework.data.redis.core.Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions().match(pattern).count(100).build())) {
                        while (cursor.hasNext()) {
                            tempKeys.add(new String(cursor.next(), StandardCharsets.UTF_8));
                        }
                    }
                    return tempKeys;
                });
                // 统一的null检查
                if (resultKeys != null) {
                    keys = resultKeys;
                }
            } catch (Exception e) {
                // 如果SCAN执行失败，尝试使用KEYS命令（仅在紧急情况下）
                try {
                    Set<String> fallbackKeys = redisTemplate.keys(pattern);
                    if (fallbackKeys != null) {
                        keys = fallbackKeys;
                    }
                } catch (Exception ex) {
                    // 记录异常但不抛出
                    ex.printStackTrace();
                }
            }
            return keys;
        }
    }
}