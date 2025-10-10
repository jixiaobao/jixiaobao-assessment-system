package com.ruoyi.saas.test;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import com.ruoyi.saas.config.StrictMultiTenantCacheConfig;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户缓存测试专用配置类
 * 为租户缓存服务测试提供必要的Spring Boot上下文和缓存配置
 */
@SpringBootConfiguration
@EnableCaching
@ComponentScan(basePackages = {
    "com.ruoyi.saas.service",
    "com.ruoyi.saas.aspect",
    "com.ruoyi.saas.context",
    "com.ruoyi.common.utils"
})
public class TenantCacheTestConfig {

    /**
     * 创建用于测试的内存缓存管理器
     * 使用Spring提供的ConcurrentMapCacheManager，避免自定义实现的复杂性
     */
    @Bean
    @Primary
    public CacheManager cacheManager() {
        // 使用Spring内置的内存缓存管理器，简单可靠
        return new ConcurrentMapCacheManager(
            "tenant_config", 
            "user_permissions", 
            "dict", 
            "system_params", 
            "user_session"
        );
    }

    /**
     * 提供模拟的TenantCacheManager实现
     * 用于测试环境，不依赖Redis，使用内存集合模拟缓存操作
     */
    @Bean
    public StrictMultiTenantCacheConfig.TenantCacheManager tenantCacheManager() {
        return new MockTenantCacheManager();
    }

    /**
     * 模拟的TenantCacheManager实现
     * 不依赖Redis，使用内存集合模拟缓存操作
     */
    @Component
    public static class MockTenantCacheManager extends com.ruoyi.saas.config.StrictMultiTenantCacheConfig.TenantCacheManager {
        
        // 使用内存ConcurrentHashMap模拟Redis缓存
        private final Map<String, Object> cacheStore = new ConcurrentHashMap<>();
        
        public MockTenantCacheManager() {
            // 初始化一些测试数据
            initializeTestData();
        }
        
        private void initializeTestData() {
            // 添加一些模拟缓存数据
            cacheStore.put("saas:tenant1:tenant_config:key1", "value1");
            cacheStore.put("saas:tenant1:user_permissions:user1", "perm1");
            cacheStore.put("saas:tenant2:tenant_config:key1", "value2");
            cacheStore.put("saas:tenant2:dict:type1", "dict1");
        }
        
        @Override
        public int clearTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return 0;
            }
            
            String pattern = "saas:" + tenantId + ":*";
            Set<String> keys = findKeys(pattern);
            
            if (!keys.isEmpty()) {
                for (String key : keys) {
                    cacheStore.remove(key);
                }
                return keys.size();
            }
            return 0;
        }
        
        @Override
        public int clearTenantCache(String tenantId, String cacheName) {
            if (tenantId == null || tenantId.isEmpty() || cacheName == null) {
                return 0;
            }
            
            String pattern = "saas:" + tenantId + ":" + cacheName + ":*";
            Set<String> keys = findKeys(pattern);
            
            if (!keys.isEmpty()) {
                for (String key : keys) {
                    cacheStore.remove(key);
                }
                return keys.size();
            }
            return 0;
        }
        
        @Override
        public boolean hasTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return false;
            }
            
            String pattern = "saas:" + tenantId + ":*";
            return !findKeys(pattern).isEmpty();
        }
        
        @Override
        public int getTenantCacheSize(String tenantId) {
            if (tenantId == null || tenantId.isEmpty()) {
                return 0;
            }
            
            String pattern = "saas:" + tenantId + ":*";
            return findKeys(pattern).size();
        }
        
        /**
         * 模拟Redis的SCAN命令，查找匹配的键
         */
        private Set<String> findKeys(String pattern) {
            Set<String> keys = new HashSet<>();
            String regexPattern = pattern.replace("*", ".*");
            
            for (String key : cacheStore.keySet()) {
                if (key.matches(regexPattern)) {
                    keys.add(key);
                }
            }
            
            return keys;
        }
    }
}