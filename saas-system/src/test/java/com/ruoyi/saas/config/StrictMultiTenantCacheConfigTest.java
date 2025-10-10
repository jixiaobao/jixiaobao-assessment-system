package com.ruoyi.saas.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.config.StrictMultiTenantCacheConfig.TenantCacheManager;

import java.util.concurrent.TimeUnit;

/**
 * 多租户缓存隔离测试
 */
@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(classes = {StrictMultiTenantCacheConfig.class})
public class StrictMultiTenantCacheConfigTest {
    
    @Autowired
    private CacheManager multiTenantCacheManager;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private TenantCacheManager tenantCacheManager;
    
    // 测试用租户ID
    private static final String TENANT_A = "tenant_a";
    private static final String TENANT_B = "tenant_b";
    
    @BeforeEach
    void setUp() {
        // 测试前清理所有相关缓存
        clearAllTestCaches();
        // 清除租户上下文
        TenantContextHolder.clear();
    }
    
    @Test
    void testTenantIsolation() {
        // 设置租户A的上下文
        TenantContextHolder.setTenantId(TENANT_A);
        
        // 存入租户A的缓存数据
        multiTenantCacheManager.getCache("test_cache").put("key1", "tenant_a_value");
        
        // 验证租户A的缓存可以正确获取
        String valueA = (String) multiTenantCacheManager.getCache("test_cache").get("key1").get();
        assertEquals("tenant_a_value", valueA);
        
        // 切换到租户B的上下文
        TenantContextHolder.setTenantId(TENANT_B);
        
        // 验证租户B无法访问租户A的缓存数据
        assertNull(multiTenantCacheManager.getCache("test_cache").get("key1"));
        
        // 存入租户B的缓存数据
        multiTenantCacheManager.getCache("test_cache").put("key1", "tenant_b_value");
        
        // 验证租户B可以正确获取自己的缓存数据
        String valueB = (String) multiTenantCacheManager.getCache("test_cache").get("key1").get();
        assertEquals("tenant_b_value", valueB);
        
        // 再次验证租户A的缓存数据不受影响
        TenantContextHolder.setTenantId(TENANT_A);
        valueA = (String) multiTenantCacheManager.getCache("test_cache").get("key1").get();
        assertEquals("tenant_a_value", valueA);
    }
    
    @Test
    void testCacheExpiration() throws InterruptedException {
        // 设置租户上下文
        TenantContextHolder.setTenantId(TENANT_A);
        
        // 直接使用RedisTemplate测试过期时间，因为CacheManager的过期时间测试需要等待
        String cacheKey = "saas:" + TENANT_A + ":test_expire_cache:test_key";
        redisTemplate.opsForValue().set(cacheKey, "expire_value", 2, TimeUnit.SECONDS);
        
        // 立即验证缓存存在
        assertNotNull(redisTemplate.opsForValue().get(cacheKey));
        
        // 等待缓存过期
        Thread.sleep(2500);
        
        // 验证缓存已过期
        assertNull(redisTemplate.opsForValue().get(cacheKey));
    }
    
    @Test
    void testCacheCleanup() {
        // 为两个租户设置缓存数据
        setTenantCache(TENANT_A, "key1", "value1");
        setTenantCache(TENANT_A, "key2", "value2");
        setTenantCache(TENANT_B, "key1", "value3");
        setTenantCache(TENANT_B, "key2", "value4");
        
        // 验证所有缓存数据都存在
        assertTrue(isCacheExists(TENANT_A, "key1"));
        assertTrue(isCacheExists(TENANT_A, "key2"));
        assertTrue(isCacheExists(TENANT_B, "key1"));
        assertTrue(isCacheExists(TENANT_B, "key2"));
        
        // 清除租户A的特定缓存
        int cleanedCount = tenantCacheManager.clearTenantCache(TENANT_A, "test_cleanup_cache");
        assertTrue(cleanedCount >= 2, "应该清除至少2个缓存键");
        
        // 验证租户A的缓存已清除，租户B的缓存不受影响
        assertFalse(isCacheExists(TENANT_A, "key1"));
        assertFalse(isCacheExists(TENANT_A, "key2"));
        assertTrue(isCacheExists(TENANT_B, "key1"));
        assertTrue(isCacheExists(TENANT_B, "key2"));
        
        // 清除租户B的所有缓存
        tenantCacheManager.clearTenantCache(TENANT_B);
        
        // 验证租户B的缓存已清除
        assertFalse(isCacheExists(TENANT_B, "key1"));
        assertFalse(isCacheExists(TENANT_B, "key2"));
    }
    
    @Test
    void testTenantCacheManagerFunctions() {
        // 设置租户缓存
        setTenantCache(TENANT_A, "test1", "value1");
        
        // 测试hasTenantCache方法
        assertTrue(tenantCacheManager.hasTenantCache(TENANT_A));
        assertFalse(tenantCacheManager.hasTenantCache("non_existent_tenant"));
        
        // 测试getTenantCacheSize方法
        int size = tenantCacheManager.getTenantCacheSize(TENANT_A);
        assertTrue(size >= 1, "缓存大小应该至少为1");
        
        // 清除缓存后验证
        tenantCacheManager.clearTenantCache(TENANT_A);
        assertFalse(tenantCacheManager.hasTenantCache(TENANT_A));
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT_A));
    }
    
    // 辅助方法：设置租户缓存
    private void setTenantCache(String tenantId, String key, String value) {
        TenantContextHolder.setTenantId(tenantId);
        multiTenantCacheManager.getCache("test_cleanup_cache").put(key, value);
    }
    
    // 辅助方法：检查缓存是否存在
    private boolean isCacheExists(String tenantId, String key) {
        TenantContextHolder.setTenantId(tenantId);
        return multiTenantCacheManager.getCache("test_cleanup_cache").get(key) != null;
    }
    
    // 辅助方法：清理所有测试缓存
    private void clearAllTestCaches() {
        try {
            redisTemplate.delete(redisTemplate.keys("saas:*:test_*"));
        } catch (Exception e) {
            // 忽略清理异常
        }
    }
}