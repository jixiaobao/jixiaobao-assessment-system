package com.ruoyi.saas.test;

import com.ruoyi.saas.config.StrictMultiTenantCacheConfig;
import com.ruoyi.saas.service.TenantCacheService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 简化版租户缓存服务测试
 * 直接测试TenantCacheService，不依赖Spring上下文
 */
public class SimpleTenantCacheServiceTest {

    private TenantCacheService tenantCacheService;
    private MockTenantCacheManager mockCacheManager;

    @BeforeEach
    void setUp() {
        // 初始化模拟的缓存管理器
        mockCacheManager = new MockTenantCacheManager();
        
        // 手动创建TenantCacheService并注入模拟的缓存管理器
        tenantCacheService = new TenantCacheService();
        
        // 使用反射设置tenantCacheManager字段
        try {
            java.lang.reflect.Field field = TenantCacheService.class.getDeclaredField("tenantCacheManager");
            field.setAccessible(true);
            field.set(tenantCacheService, mockCacheManager);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set tenantCacheManager field", e);
        }
    }

    @Test
    void testClearAllTenantCache() {
        // 测试清除指定租户的所有缓存
        int clearedCount = tenantCacheService.clearAllTenantCache("tenant1");
        assertTrue(clearedCount >= 2, "Should clear at least 2 cache entries");
        assertFalse(tenantCacheService.hasTenantCache("tenant1"), "Tenant1 should have no cache left");
        assertTrue(tenantCacheService.hasTenantCache("tenant2"), "Tenant2 cache should not be affected");
    }

    @Test
    void testClearTenantConfigCache() {
        // 测试清除指定租户的配置缓存
        int clearedCount = tenantCacheService.clearTenantConfigCache("tenant2");
        assertTrue(clearedCount >= 1, "Should clear at least 1 config cache entry");
        
        // 验证其他缓存未被清除
        assertTrue(tenantCacheService.hasTenantCache("tenant2"), "Tenant2 should still have other cache entries");
    }

    @Test
    void testGetTenantCacheSize() {
        // 测试获取租户缓存大小
        int size = tenantCacheService.getTenantCacheSize("tenant2");
        assertTrue(size >= 2, "Tenant2 should have at least 2 cache entries");
        
        // 清除后再次检查大小
        tenantCacheService.clearAllTenantCache("tenant2");
        assertEquals(0, tenantCacheService.getTenantCacheSize("tenant2"), "Size should be 0 after clearing");
    }

    @Test
    void testInvalidTenantId() {
        // 测试无效的租户ID处理
        assertEquals(0, tenantCacheService.clearAllTenantCache(null), "Should return 0 for null tenantId");
        assertEquals(0, tenantCacheService.clearAllTenantCache(""), "Should return 0 for empty tenantId");
        assertFalse(tenantCacheService.hasTenantCache(null), "Should return false for null tenantId");
        assertFalse(tenantCacheService.hasTenantCache(""), "Should return false for empty tenantId");
        assertEquals(0, tenantCacheService.getTenantCacheSize(null), "Should return 0 for null tenantId");
        assertEquals(0, tenantCacheService.getTenantCacheSize(""), "Should return 0 for empty tenantId");
    }

    /**
     * 模拟的TenantCacheManager实现
     */
    public static class MockTenantCacheManager extends StrictMultiTenantCacheConfig.TenantCacheManager {
        
        private final java.util.Map<String, java.util.Set<String>> tenantCaches = new java.util.HashMap<>();
        
        public MockTenantCacheManager() {
            // 初始化测试数据
            java.util.Set<String> tenant1Set = new java.util.HashSet<>();
            tenant1Set.add("saas:tenant1:tenant_config:key1");
            tenant1Set.add("saas:tenant1:user_permissions:user1");
            tenantCaches.put("tenant1", tenant1Set);
            
            java.util.Set<String> tenant2Set = new java.util.HashSet<>();
            tenant2Set.add("saas:tenant2:tenant_config:key1");
            tenant2Set.add("saas:tenant2:dict:type1");
            tenantCaches.put("tenant2", tenant2Set);
        }
        
        @Override
        public int clearTenantCache(String tenantId) {
            if (tenantId == null || tenantId.isEmpty() || !tenantCaches.containsKey(tenantId)) {
                return 0;
            }
            
            int size = tenantCaches.get(tenantId).size();
            tenantCaches.get(tenantId).clear();
            return size;
        }
        
        @Override
        public int clearTenantCache(String tenantId, String cacheName) {
            if (tenantId == null || tenantId.isEmpty() || cacheName == null || !tenantCaches.containsKey(tenantId)) {
                return 0;
            }
            
            java.util.Set<String> keys = tenantCaches.get(tenantId);
            java.util.Iterator<String> iterator = keys.iterator();
            int count = 0;
            
            while (iterator.hasNext()) {
                String key = iterator.next();
                if (key.contains(tenantId + ":" + cacheName)) {
                    iterator.remove();
                    count++;
                }
            }
            
            return count;
        }
        
        @Override
        public boolean hasTenantCache(String tenantId) {
            return tenantId != null && !tenantId.isEmpty() && 
                   tenantCaches.containsKey(tenantId) && 
                   !tenantCaches.get(tenantId).isEmpty();
        }
        
        @Override
        public int getTenantCacheSize(String tenantId) {
            if (tenantId == null || tenantId.isEmpty() || !tenantCaches.containsKey(tenantId)) {
                return 0;
            }
            return tenantCaches.get(tenantId).size();
        }
    }
}