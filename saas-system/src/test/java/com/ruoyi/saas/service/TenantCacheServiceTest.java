package com.ruoyi.saas.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.test.TenantCacheTestConfig;
import com.ruoyi.saas.service.impl.TenantServiceImpl;
import java.util.Date;

/**
 * 租户缓存服务测试类
 * 验证缓存清除机制的正确性：
 * 1. 租户数据更新后缓存立即失效
 * 2. 缓存清除不影响其他租户
 * 3. 缓存一致性得到保证
 */
@SpringBootTest(classes = TenantCacheTestConfig.class)
public class TenantCacheServiceTest {
    
    @Autowired
    private CacheManager multiTenantCacheManager;
    
    @Autowired
    private TenantCacheService tenantCacheService;
    
    @Autowired
    private TenantServiceImpl tenantService;
    
    private static final String TENANT_A = "test_tenant_a";
    private static final String TENANT_B = "test_tenant_b";
    private static final String TENANT_CONFIG_CACHE = "tenant_config";
    private static final String TEST_CONFIG_KEY = "test_config_key";
    private static final String TEST_CONFIG_VALUE_1 = "config_value_1";
    private static final String TEST_CONFIG_VALUE_2 = "config_value_2";
    
    @BeforeEach
    public void setUp() {
        // 清理测试环境
        TenantContextHolder.clear();
        
        // 清除测试租户的缓存
        tenantCacheService.clearAllTenantCache(TENANT_A);
        tenantCacheService.clearAllTenantCache(TENANT_B);
    }
    
    /**
     * 测试租户数据更新后缓存立即失效
     */
    @Test
    public void testCacheInvalidationAfterDataUpdate() {
        // 1. 设置租户A的上下文
        TenantContextHolder.setTenantId(TENANT_A);
        
        // 2. 向租户A的配置缓存中放入数据
        multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).put(TEST_CONFIG_KEY, TEST_CONFIG_VALUE_1);
        
        // 3. 验证缓存数据存在且正确
        String cachedValue = (String) multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE)
                .get(TEST_CONFIG_KEY).get();
        assertEquals(TEST_CONFIG_VALUE_1, cachedValue, "缓存值应该等于设置的值");
        
        // 4. 执行租户数据更新操作（这里使用activateTenant方法作为触发点）
        Date futureDate = new Date(System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000); // 30天后
        tenantService.activateTenant(TENANT_A, futureDate);
        
        // 5. 验证配置缓存已被清除
        Object cacheValue = multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).get(TEST_CONFIG_KEY);
        assertNull(cacheValue, "数据更新后缓存应该失效");
    }
    
    /**
     * 测试缓存清除不影响其他租户
     */
    @Test
    public void testCacheCleanupDoesNotAffectOtherTenants() {
        // 1. 为两个租户分别设置缓存
        
        // 设置租户A的缓存
        TenantContextHolder.setTenantId(TENANT_A);
        multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).put(TEST_CONFIG_KEY, TEST_CONFIG_VALUE_1);
        
        // 设置租户B的缓存
        TenantContextHolder.setTenantId(TENANT_B);
        multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).put(TEST_CONFIG_KEY, TEST_CONFIG_VALUE_2);
        
        // 2. 验证两个租户的缓存都存在且值正确
        TenantContextHolder.setTenantId(TENANT_A);
        String valueA = (String) multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE)
                .get(TEST_CONFIG_KEY).get();
        assertEquals(TEST_CONFIG_VALUE_1, valueA, "租户A的缓存值应该正确");
        
        TenantContextHolder.setTenantId(TENANT_B);
        String valueB = (String) multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE)
                .get(TEST_CONFIG_KEY).get();
        assertEquals(TEST_CONFIG_VALUE_2, valueB, "租户B的缓存值应该正确");
        
        // 3. 清除租户A的配置缓存
        tenantCacheService.clearTenantConfigCache(TENANT_A);
        
        // 4. 验证租户A的缓存已清除，租户B的缓存不受影响
        TenantContextHolder.setTenantId(TENANT_A);
        Object cacheValueA = multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).get(TEST_CONFIG_KEY);
        assertNull(cacheValueA, "租户A的缓存应该被清除");
        
        TenantContextHolder.setTenantId(TENANT_B);
        String cacheValueB = (String) multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE)
                .get(TEST_CONFIG_KEY).get();
        assertEquals(TEST_CONFIG_VALUE_2, cacheValueB, "租户B的缓存应该不受影响");
    }
    
    /**
     * 测试删除租户时清除所有相关缓存
     */
    @Test
    public void testDeleteTenantClearsAllCaches() {
        // 1. 设置租户A的多个类型的缓存
        TenantContextHolder.setTenantId(TENANT_A);
        
        // 配置缓存
        multiTenantCacheManager.getCache("tenant_config").put(TEST_CONFIG_KEY, TEST_CONFIG_VALUE_1);
        
        // 用户权限缓存
        multiTenantCacheManager.getCache("user_permissions").put("permission_key", "permission_value");
        
        // 字典缓存
        multiTenantCacheManager.getCache("dict").put("dict_key", "dict_value");
        
        // 2. 验证所有缓存都存在
        TenantContextHolder.setTenantId(TENANT_A);
        assertNotNull(multiTenantCacheManager.getCache("tenant_config").get(TEST_CONFIG_KEY), 
                "租户配置缓存应该存在");
        assertNotNull(multiTenantCacheManager.getCache("user_permissions").get("permission_key"), 
                "用户权限缓存应该存在");
        assertNotNull(multiTenantCacheManager.getCache("dict").get("dict_key"), 
                "字典缓存应该存在");
        
        // 3. 模拟删除租户操作（这里我们直接调用缓存服务的方法，因为删除真实租户可能有其他副作用）
        tenantCacheService.clearAllTenantCache(TENANT_A);
        
        // 4. 验证所有缓存都已清除
        TenantContextHolder.setTenantId(TENANT_A);
        assertNull(multiTenantCacheManager.getCache("tenant_config").get(TEST_CONFIG_KEY), 
                "租户配置缓存应该被清除");
        assertNull(multiTenantCacheManager.getCache("user_permissions").get("permission_key"), 
                "用户权限缓存应该被清除");
        assertNull(multiTenantCacheManager.getCache("dict").get("dict_key"), 
                "字典缓存应该被清除");
    }
    
    /**
     * 测试缓存管理工具方法
     */
    @Test
    public void testTenantCacheManagerUtilityMethods() {
        // 1. 初始状态下，租户A不应有缓存
        assertFalse(tenantCacheService.hasTenantCache(TENANT_A), "初始状态下不应有缓存");
        assertEquals(0, tenantCacheService.getTenantCacheSize(TENANT_A), "初始缓存大小应为0");
        
        // 2. 设置租户A的缓存
        TenantContextHolder.setTenantId(TENANT_A);
        multiTenantCacheManager.getCache(TENANT_CONFIG_CACHE).put(TEST_CONFIG_KEY, TEST_CONFIG_VALUE_1);
        multiTenantCacheManager.getCache("user_permissions").put("permission_key", "permission_value");
        
        // 3. 验证缓存存在且大小正确
        assertTrue(tenantCacheService.hasTenantCache(TENANT_A), "设置缓存后应检测到缓存存在");
        // 注意：实际缓存大小可能大于2，因为RedisTemplate可能会创建一些额外的键
        assertTrue(tenantCacheService.getTenantCacheSize(TENANT_A) >= 2, "缓存大小应该至少为2");
        
        // 4. 清除缓存后验证
        tenantCacheService.clearAllTenantCache(TENANT_A);
        assertFalse(tenantCacheService.hasTenantCache(TENANT_A), "清除缓存后不应检测到缓存存在");
        assertEquals(0, tenantCacheService.getTenantCacheSize(TENANT_A), "清除缓存后大小应为0");
    }
}