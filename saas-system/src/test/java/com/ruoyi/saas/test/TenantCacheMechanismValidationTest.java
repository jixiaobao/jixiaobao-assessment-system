package com.ruoyi.saas.test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * 租户缓存机制验证测试
 * 纯单元测试，不依赖Spring Boot上下文
 * 直接验证缓存清除机制的三个关键点
 */
public class TenantCacheMechanismValidationTest {

    private TenantCacheTestConfig.MockTenantCacheManager mockCacheManager;
    private static final String TENANT1 = "test_tenant1";
    private static final String TENANT2 = "test_tenant2";
    private static final String CACHE_NAME = "tenant_config";
    
    @BeforeEach
    void setUp() {
        // 创建模拟缓存管理器实例
        mockCacheManager = new TenantCacheTestConfig.MockTenantCacheManager();
        // 清除初始数据以便测试
        try {
            // 使用反射获取cacheStore字段来清理数据
            Field cacheStoreField = TenantCacheTestConfig.MockTenantCacheManager.class.getDeclaredField("cacheStore");
            cacheStoreField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> cacheStore = (Map<String, Object>) cacheStoreField.get(mockCacheManager);
            cacheStore.clear();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * 测试1：验证数据更新后缓存立即失效
     */
    @Test
    void testCacheInvalidationAfterUpdate() {
        // 1. 添加测试数据
        addTestData(TENANT1);
        
        // 2. 验证缓存存在
        assertTrue(mockCacheManager.hasTenantCache(TENANT1), "租户1应该有缓存数据");
        int initialSize = mockCacheManager.getTenantCacheSize(TENANT1);
        assertTrue(initialSize > 0, "初始缓存大小应该大于0");
        
        // 3. 清除缓存（模拟数据更新后的操作）
        int clearedCount = mockCacheManager.clearTenantCache(TENANT1);
        
        // 4. 验证缓存立即失效
        assertEquals(initialSize, clearedCount, "清除的缓存数量应该等于初始缓存大小");
        assertFalse(mockCacheManager.hasTenantCache(TENANT1), "清除后缓存应该立即失效");
        assertEquals(0, mockCacheManager.getTenantCacheSize(TENANT1), "清除后缓存大小应该为0");
    }
    
    /**
     * 测试2：验证缓存清除不影响其他租户
     */
    @Test
    void testCacheClearDoesNotAffectOtherTenants() {
        // 1. 为两个租户添加数据
        addTestData(TENANT1);
        addTestData(TENANT2);
        
        // 2. 验证两个租户都有缓存
        assertTrue(mockCacheManager.hasTenantCache(TENANT1), "租户1应该有缓存");
        assertTrue(mockCacheManager.hasTenantCache(TENANT2), "租户2应该有缓存");
        
        int tenant2InitialSize = mockCacheManager.getTenantCacheSize(TENANT2);
        assertTrue(tenant2InitialSize > 0, "租户2的初始缓存大小应该大于0");
        
        // 3. 只清除租户1的缓存
        mockCacheManager.clearTenantCache(TENANT1);
        
        // 4. 验证租户1的缓存已清除
        assertFalse(mockCacheManager.hasTenantCache(TENANT1), "租户1的缓存应该已清除");
        
        // 5. 验证租户2的缓存不受影响
        assertTrue(mockCacheManager.hasTenantCache(TENANT2), "租户2的缓存不应该受影响");
        assertEquals(tenant2InitialSize, mockCacheManager.getTenantCacheSize(TENANT2), 
                "租户2的缓存大小应该保持不变");
    }
    
    /**
     * 测试3：验证缓存一致性
     */
    @Test
    void testCacheConsistency() {
        // 1. 添加不同类型的缓存数据
        addTestDataWithDifferentCacheTypes(TENANT1);
        
        // 2. 验证初始状态
        int totalSize = mockCacheManager.getTenantCacheSize(TENANT1);
        assertTrue(totalSize > 1, "应该有多种类型的缓存数据");
        
        // 3. 只清除特定缓存类型
        int clearedCount = mockCacheManager.clearTenantCache(TENANT1, CACHE_NAME);
        assertTrue(clearedCount > 0, "应该清除至少一个缓存项");
        
        // 4. 验证总数减少但不等于零（其他缓存类型保留）
        int remainingSize = mockCacheManager.getTenantCacheSize(TENANT1);
        assertEquals(totalSize - clearedCount, remainingSize, 
                "清除特定缓存后总数应该正确减少");
        assertTrue(remainingSize > 0, "应该保留其他类型的缓存");
        
        // 5. 验证hasTenantCache和getTenantCacheSize的一致性
        assertTrue(mockCacheManager.hasTenantCache(TENANT1), 
                "有剩余缓存时hasTenantCache应该返回true");
        assertTrue(mockCacheManager.getTenantCacheSize(TENANT1) > 0, 
                "有剩余缓存时大小应该大于0");
        
        // 6. 清除所有缓存
        mockCacheManager.clearTenantCache(TENANT1);
        
        // 7. 验证完全清除后的一致性
        assertFalse(mockCacheManager.hasTenantCache(TENANT1), "完全清除后hasTenantCache应该返回false");
        assertEquals(0, mockCacheManager.getTenantCacheSize(TENANT1), "完全清除后大小应该为0");
    }
    
    /**
     * 测试4：验证空租户ID的处理
     */
    @Test
    void testEmptyTenantIdHandling() {
        // 验证空租户ID处理的一致性
        assertEquals(0, mockCacheManager.clearTenantCache(null), "空租户ID应该返回0");
        assertEquals(0, mockCacheManager.clearTenantCache(""), "空字符串租户ID应该返回0");
        assertFalse(mockCacheManager.hasTenantCache(null), "空租户IDhasTenantCache应该返回false");
        assertFalse(mockCacheManager.hasTenantCache(""), "空字符串租户IDhasTenantCache应该返回false");
        assertEquals(0, mockCacheManager.getTenantCacheSize(null), "空租户ID缓存大小应该为0");
        assertEquals(0, mockCacheManager.getTenantCacheSize(""), "空字符串租户ID缓存大小应该为0");
    }
    
    /**
     * 添加测试数据
     */
    private void addTestData(String tenantId) {
        try {
            Field cacheStoreField = TenantCacheTestConfig.MockTenantCacheManager.class.getDeclaredField("cacheStore");
            cacheStoreField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> cacheStore = (Map<String, Object>) cacheStoreField.get(mockCacheManager);
            
            // 添加几条测试数据
            cacheStore.put("saas:" + tenantId + ":tenant_config:key1", "value1");
            cacheStore.put("saas:" + tenantId + ":user_permissions:user1", "perm1");
        } catch (Exception e) {
            e.printStackTrace();
            fail("无法添加测试数据: " + e.getMessage());
        }
    }
    
    /**
     * 添加不同缓存类型的测试数据
     */
    private void addTestDataWithDifferentCacheTypes(String tenantId) {
        try {
            Field cacheStoreField = TenantCacheTestConfig.MockTenantCacheManager.class.getDeclaredField("cacheStore");
            cacheStoreField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> cacheStore = (Map<String, Object>) cacheStoreField.get(mockCacheManager);
            
            // 添加不同类型的缓存数据
            cacheStore.put("saas:" + tenantId + ":tenant_config:key1", "value1");
            cacheStore.put("saas:" + tenantId + ":tenant_config:key2", "value2");
            cacheStore.put("saas:" + tenantId + ":user_permissions:user1", "perm1");
            cacheStore.put("saas:" + tenantId + ":dict:type1", "dict1");
            cacheStore.put("saas:" + tenantId + ":system_params:param1", "param1");
        } catch (Exception e) {
            e.printStackTrace();
            fail("无法添加不同类型的测试数据: " + e.getMessage());
        }
    }
}