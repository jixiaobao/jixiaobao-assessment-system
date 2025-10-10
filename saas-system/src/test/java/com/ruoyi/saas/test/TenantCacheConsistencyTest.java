package com.ruoyi.saas.test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import com.ruoyi.saas.config.StrictMultiTenantCacheConfig;
import com.ruoyi.saas.context.TenantContextHolder;

import java.util.concurrent.TimeUnit;

/**
 * 租户缓存一致性验证测试
 * 专门验证：
 * 1. 数据更新后缓存立即失效
 * 2. 缓存清除不影响其他租户
 * 3. 缓存一致性得到保证
 */
@SpringBootTest
@ActiveProfiles("test")
public class TenantCacheConsistencyTest {

    @Autowired
    private CacheManager cacheManager;
    
    @Autowired
    private StrictMultiTenantCacheConfig.TenantCacheManager tenantCacheManager;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String TENANT1 = "tenant1";
    private static final String TENANT2 = "tenant2";
    private static final String CACHE_NAME = "tenant_config";
    private static final String KEY = "test_key";
    
    @BeforeEach
    void setUp() {
        // 清理测试数据
        tenantCacheManager.clearTenantCache(TENANT1);
        tenantCacheManager.clearTenantCache(TENANT2);
        // 确保测试开始时没有缓存数据
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT1));
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT2));
    }
    
    /**
     * 测试1：验证数据更新后缓存立即失效
     */
    @Test
    void testCacheInvalidationAfterDataUpdate() {
        // 1. 设置租户上下文并缓存数据
        TenantContextHolder.setTenantId(TENANT1);
        Cache cache = cacheManager.getCache(CACHE_NAME);
        assertNotNull(cache, "缓存管理器未初始化");
        
        // 2. 存储初始值
        String initialValue = "initial_value";
        cache.put(KEY, initialValue);
        
        // 3. 验证缓存存在并包含正确的值
        Cache.ValueWrapper wrapper = cache.get(KEY);
        assertNotNull(wrapper, "缓存键不存在");
        assertEquals(initialValue, wrapper.get(), "缓存值不正确");
        
        // 4. 清除特定租户的特定缓存
        int clearedCount = tenantCacheManager.clearTenantCache(TENANT1, CACHE_NAME);
        assertTrue(clearedCount > 0, "应该清除至少一个缓存项");
        
        // 5. 验证缓存已失效
        wrapper = cache.get(KEY);
        assertNull(wrapper, "缓存应该失效但仍然存在");
        
        // 6. 验证缓存完全清除（键不存在）
        String redisKey = "saas:" + TENANT1 + ":" + CACHE_NAME + ":" + KEY;
        assertNull(redisTemplate.opsForValue().get(redisKey), "Redis中的键应该不存在");
    }
    
    /**
     * 测试2：验证缓存清除不影响其他租户
     */
    @Test
    void testCacheClearDoesNotAffectOtherTenants() {
        // 1. 为租户1设置缓存
        TenantContextHolder.setTenantId(TENANT1);
        Cache cache1 = cacheManager.getCache(CACHE_NAME);
        cache1.put(KEY, "tenant1_value");
        
        // 2. 为租户2设置缓存
        TenantContextHolder.setTenantId(TENANT2);
        Cache cache2 = cacheManager.getCache(CACHE_NAME);
        cache2.put(KEY, "tenant2_value");
        
        // 3. 验证两个租户都有缓存数据
        assertEquals(1, tenantCacheManager.getTenantCacheSize(TENANT1), "租户1应该有1个缓存项");
        assertEquals(1, tenantCacheManager.getTenantCacheSize(TENANT2), "租户2应该有1个缓存项");
        
        // 4. 清除租户1的缓存
        int clearedCount = tenantCacheManager.clearTenantCache(TENANT1);
        assertTrue(clearedCount > 0, "应该清除至少一个缓存项");
        
        // 5. 验证租户1的缓存已清除
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT1), "租户1的缓存应该被清除");
        
        // 6. 验证租户2的缓存未受影响
        assertEquals(1, tenantCacheManager.getTenantCacheSize(TENANT2), "租户2的缓存不应受影响");
        
        // 7. 验证租户2的缓存值仍然正确
        TenantContextHolder.setTenantId(TENANT2);
        Cache.ValueWrapper wrapper = cache2.get(KEY);
        assertNotNull(wrapper, "租户2的缓存键应该存在");
        assertEquals("tenant2_value", wrapper.get(), "租户2的缓存值应该保持不变");
    }
    
    /**
     * 测试3：验证缓存一致性
     */
    @Test
    void testCacheConsistency() throws InterruptedException {
        TenantContextHolder.setTenantId(TENANT1);
        Cache cache = cacheManager.getCache(CACHE_NAME);
        
        // 1. 写入初始数据
        String initialValue = "value_v1";
        cache.put(KEY, initialValue);
        
        // 2. 验证Spring缓存和Redis中的数据一致性
        Cache.ValueWrapper wrapper = cache.get(KEY);
        assertNotNull(wrapper, "缓存键应该存在");
        assertEquals(initialValue, wrapper.get(), "Spring缓存值应该正确");
        
        String redisKey = "saas:" + TENANT1 + ":" + CACHE_NAME + ":" + KEY;
        Object redisValue = redisTemplate.opsForValue().get(redisKey);
        assertNotNull(redisValue, "Redis中应该存在键");
        assertTrue(redisValue.toString().contains(initialValue), "Redis值应该包含初始值");
        
        // 3. 模拟数据更新（通过API更新）
        // 先清除缓存，然后设置新值
        tenantCacheManager.clearTenantCache(TENANT1, CACHE_NAME);
        
        // 4. 验证缓存已清除
        assertNull(cache.get(KEY), "缓存应该已清除");
        assertNull(redisTemplate.opsForValue().get(redisKey), "Redis中的键应该已清除");
        
        // 5. 写入新值
        String updatedValue = "value_v2";
        cache.put(KEY, updatedValue);
        
        // 6. 验证新值的一致性
        wrapper = cache.get(KEY);
        assertNotNull(wrapper, "更新后缓存键应该存在");
        assertEquals(updatedValue, wrapper.get(), "Spring缓存值应该已更新");
        
        // 给Redis一点时间同步
        TimeUnit.MILLISECONDS.sleep(100);
        
        redisValue = redisTemplate.opsForValue().get(redisKey);
        assertNotNull(redisValue, "Redis中应该再次存在键");
        assertTrue(redisValue.toString().contains(updatedValue), "Redis值应该已更新");
        assertFalse(redisValue.toString().contains(initialValue), "Redis值不应该包含旧值");
    }
    
    /**
     * 测试4：验证批量操作的一致性
     */
    @Test
    void testBulkOperationConsistency() {
        TenantContextHolder.setTenantId(TENANT1);
        
        // 1. 添加多个缓存项
        for (int i = 1; i <= 5; i++) {
            Cache cache = cacheManager.getCache(CACHE_NAME);
            cache.put(KEY + i, "value" + i);
        }
        
        // 2. 验证所有缓存项都已添加
        assertEquals(5, tenantCacheManager.getTenantCacheSize(TENANT1), "应该有5个缓存项");
        
        // 3. 批量清除所有租户缓存
        int clearedCount = tenantCacheManager.clearTenantCache(TENANT1);
        assertEquals(5, clearedCount, "应该清除5个缓存项");
        
        // 4. 验证所有缓存项都已清除
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT1), "所有缓存项应该被清除");
        
        // 5. 验证Spring缓存中确实没有数据
        Cache cache = cacheManager.getCache(CACHE_NAME);
        for (int i = 1; i <= 5; i++) {
            assertNull(cache.get(KEY + i), "缓存项" + i + "应该不存在");
        }
    }
}