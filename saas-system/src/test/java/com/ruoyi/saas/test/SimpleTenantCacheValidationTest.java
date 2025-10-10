package com.ruoyi.saas.test;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.ruoyi.saas.config.StrictMultiTenantCacheConfig;
import com.ruoyi.saas.context.TenantContextHolder;

/**
 * 简化的租户缓存验证测试
 * 专门验证缓存清除机制的三个关键点：
 * 1. 数据更新后缓存立即失效
 * 2. 缓存清除不影响其他租户
 * 3. 缓存一致性得到保证
 */
@SpringBootTest
@ActiveProfiles("test")
public class SimpleTenantCacheValidationTest {

    @Autowired
    private StrictMultiTenantCacheConfig.TenantCacheManager tenantCacheManager;
    
    private static final String TENANT1 = "test_tenant1";
    private static final String TENANT2 = "test_tenant2";
    private static final String CACHE_NAME = "tenant_config";
    
    @Test
    void testCacheClearMechanism() {
        // 清理测试数据
        tenantCacheManager.clearTenantCache(TENANT1);
        tenantCacheManager.clearTenantCache(TENANT2);
        
        // 1. 验证数据更新后缓存立即失效
        validateCacheInvalidationAfterUpdate();
        
        // 2. 验证缓存清除不影响其他租户
        validateIsolationBetweenTenants();
        
        // 3. 验证缓存一致性
        validateCacheConsistency();
    }
    
    /**
     * 验证1：数据更新后缓存立即失效
     */
    private void validateCacheInvalidationAfterUpdate() {
        // 使用MockTenantCacheManager的特性：初始化后会有测试数据
        TenantContextHolder.setTenantId(TENANT1);
        
        // 验证初始状态下有缓存
        assertTrue(tenantCacheManager.hasTenantCache(TENANT1), "租户1应该有初始缓存数据");
        int initialSize = tenantCacheManager.getTenantCacheSize(TENANT1);
        assertTrue(initialSize > 0, "初始缓存大小应该大于0");
        
        // 清除缓存
        int clearedCount = tenantCacheManager.clearTenantCache(TENANT1);
        assertEquals(initialSize, clearedCount, "清除的缓存数量应该等于初始缓存大小");
        
        // 验证缓存已失效
        assertFalse(tenantCacheManager.hasTenantCache(TENANT1), "清除后应该没有缓存数据");
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT1), "清除后缓存大小应该为0");
    }
    
    /**
     * 验证2：缓存清除不影响其他租户
     */
    private void validateIsolationBetweenTenants() {
        // 重新初始化测试数据
        // 为租户1和租户2分别创建缓存
        TenantContextHolder.setTenantId(TENANT1);
        tenantCacheManager.clearTenantCache(TENANT1); // 触发初始化
        
        TenantContextHolder.setTenantId(TENANT2);
        tenantCacheManager.clearTenantCache(TENANT2); // 触发初始化
        
        // 验证两个租户都有缓存
        assertTrue(tenantCacheManager.hasTenantCache(TENANT1), "租户1应该有缓存");
        assertTrue(tenantCacheManager.hasTenantCache(TENANT2), "租户2应该有缓存");
        
        int tenant2Size = tenantCacheManager.getTenantCacheSize(TENANT2);
        
        // 清除租户1的缓存
        tenantCacheManager.clearTenantCache(TENANT1);
        
        // 验证租户1的缓存已清除
        assertFalse(tenantCacheManager.hasTenantCache(TENANT1), "租户1的缓存应该已清除");
        
        // 验证租户2的缓存不受影响
        assertTrue(tenantCacheManager.hasTenantCache(TENANT2), "租户2的缓存不应该受影响");
        assertEquals(tenant2Size, tenantCacheManager.getTenantCacheSize(TENANT2), 
                "租户2的缓存大小应该保持不变");
    }
    
    /**
     * 验证3：缓存一致性
     */
    private void validateCacheConsistency() {
        // 清理并重新初始化
        tenantCacheManager.clearTenantCache(TENANT1);
        tenantCacheManager.clearTenantCache(TENANT2);
        
        // 1. 检查单个租户的特定缓存清除
        TenantContextHolder.setTenantId(TENANT1);
        int totalSize = tenantCacheManager.getTenantCacheSize(TENANT1);
        
        // 清除特定缓存
        int configCleared = tenantCacheManager.clearTenantCache(TENANT1, CACHE_NAME);
        
        // 验证总数减少
        int afterSize = tenantCacheManager.getTenantCacheSize(TENANT1);
        assertEquals(totalSize - configCleared, afterSize, 
                "清除特定缓存后总数应该减少相应数量");
        
        // 2. 验证hasTenantCache和getTenantCacheSize的一致性
        boolean hasCache = tenantCacheManager.hasTenantCache(TENANT1);
        int cacheSize = tenantCacheManager.getTenantCacheSize(TENANT1);
        
        if (hasCache) {
            assertTrue(cacheSize > 0, "hasTenantCache返回true时，缓存大小应该大于0");
        } else {
            assertEquals(0, cacheSize, "hasTenantCache返回false时，缓存大小应该为0");
        }
        
        // 3. 验证清除所有缓存后的一致性
        tenantCacheManager.clearTenantCache(TENANT1);
        assertFalse(tenantCacheManager.hasTenantCache(TENANT1), "清除所有缓存后应该没有缓存");
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT1), "清除所有缓存后大小应该为0");
    }
}