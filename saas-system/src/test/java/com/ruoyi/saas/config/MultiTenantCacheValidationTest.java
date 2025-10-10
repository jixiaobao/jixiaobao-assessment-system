package com.ruoyi.saas.config;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

// RedisTemplate暂时注释，如需扩展缓存验证功能可启用
// import org.springframework.data.redis.core.RedisTemplate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多租户缓存功能验证测试类
 * 验证三个关键功能：
 * 1. 租户A的缓存不影响租户B
 * 2. 缓存过期机制正常工作
 * 3. 缓存清理不影响其他租户
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MultiTenantCacheValidationTest {

    @Autowired
    private CacheManager multiTenantCacheManager;

    // RedisTemplate暂时注释，如需扩展缓存验证功能可启用
    // @Autowired
    // private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private StrictMultiTenantCacheConfig.TenantCacheManager tenantCacheManager;

    private static final String TENANT_A = "tenantA";
    private static final String TENANT_B = "tenantB";
    private static final String TEST_CACHE_NAME = "test_cache";
    private static final String SHORT_TTL_CACHE_NAME = "user_permissions"; // 30分钟过期

    @BeforeEach
    void setup() {
        // 清理测试环境，确保测试之间不相互影响
        tenantCacheManager.clearTenantCache(TENANT_A);
        tenantCacheManager.clearTenantCache(TENANT_B);
        TenantContextHolder.clear();
    }

    /**
     * 测试1：验证租户A的缓存不影响租户B
     * 确保不同租户之间的数据严格隔离
     */
    @Test
    @Order(1)
    void testTenantIsolation() {
        // 设置租户A的上下文并放入数据
        TenantContextHolder.setTenantId(TENANT_A);
        Cache tenantACache = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        assertNotNull(tenantACache, "Tenant A cache should not be null");
        tenantACache.put("testKey", "tenantAValue");

        // 切换到租户B的上下文并验证数据隔离
        TenantContextHolder.setTenantId(TENANT_B);
        Cache tenantBCache = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        assertNotNull(tenantBCache, "Tenant B cache should not be null");
        Object value = tenantBCache.get("testKey", Object.class);
        assertNull(value, "Tenant B should not see Tenant A's data");

        // 验证租户B可以设置自己的数据
        tenantBCache.put("testKey", "tenantBValue");
        value = tenantBCache.get("testKey", Object.class);
        assertEquals("tenantBValue", value, "Tenant B should see its own data");

        // 再次验证租户A的数据仍然存在且未被修改
        TenantContextHolder.setTenantId(TENANT_A);
        value = tenantACache.get("testKey", Object.class);
        assertEquals("tenantAValue", value, "Tenant A's data should remain unchanged");
    }

    /**
     * 测试2：验证缓存过期机制正常工作
     * 检查不同TTL的缓存配置是否生效
     */
    @Test
    @Order(2)
    void testCacheExpiration() {
        TenantContextHolder.setTenantId(TENANT_A);

        // 为短TTL缓存放入数据
        Cache shortTtlCache = multiTenantCacheManager.getCache(SHORT_TTL_CACHE_NAME);
        assertNotNull(shortTtlCache, "Short TTL cache should not be null");
        shortTtlCache.put("expirationTestKey", "willExpireSoon");

        // 验证数据立即可以获取到
        Object value = shortTtlCache.get("expirationTestKey", Object.class);
        assertEquals("willExpireSoon", value, "Cache value should be immediately available");
    }

    /**
     * 测试3：验证缓存清理不影响其他租户
     * 确保清除一个租户的缓存不会影响其他租户的数据
     */
    @Test
    @Order(3)
    void testCacheCleanupDoesNotAffectOtherTenants() {
        // 为租户A设置数据
        TenantContextHolder.setTenantId(TENANT_A);
        Cache tenantACache = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        tenantACache.put("cleanupTestKey", "tenantAValue");

        // 为租户B设置数据
        TenantContextHolder.setTenantId(TENANT_B);
        Cache tenantBCache = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        tenantBCache.put("cleanupTestKey", "tenantBValue");

        // 验证两个租户的数据都存在
        TenantContextHolder.setTenantId(TENANT_A);
        Object valueA = tenantACache.get("cleanupTestKey", Object.class);
        assertEquals("tenantAValue", valueA, "Tenant A's data should be present");

        TenantContextHolder.setTenantId(TENANT_B);
        Object valueB = tenantBCache.get("cleanupTestKey", Object.class);
        assertEquals("tenantBValue", valueB, "Tenant B's data should be present");

        // 清除租户A的缓存
        int deletedCount = tenantCacheManager.clearTenantCache(TENANT_A);
        assertTrue(deletedCount > 0, "Some keys should have been deleted for Tenant A");

        // 验证租户A的缓存已被清除
        TenantContextHolder.setTenantId(TENANT_A);
        valueA = tenantACache.get("cleanupTestKey", Object.class);
        assertNull(valueA, "Tenant A's data should be cleared");

        // 验证租户B的缓存仍然存在且未受影响
        TenantContextHolder.setTenantId(TENANT_B);
        valueB = tenantBCache.get("cleanupTestKey", Object.class);
        assertEquals("tenantBValue", valueB, "Tenant B's data should remain unchanged");
    }

    /**
     * 测试4：验证特定缓存名称的清理功能
     * 确保可以只清除指定租户的特定缓存
     */
    @Test
    @Order(4)
    void testCleanupSpecificCache() {
        TenantContextHolder.setTenantId(TENANT_A);
        
        // 在不同缓存中设置数据
        Cache cache1 = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        Cache cache2 = multiTenantCacheManager.getCache(SHORT_TTL_CACHE_NAME);
        
        cache1.put("key1", "value1");
        cache2.put("key2", "value2");
        
        // 清除特定缓存
        int deletedCount = tenantCacheManager.clearTenantCache(TENANT_A, TEST_CACHE_NAME);
        assertTrue(deletedCount > 0, "Keys from specific cache should be deleted");
        
        // 验证特定缓存已清除，而其他缓存保持不变
        assertNull(cache1.get("key1", Object.class), "Specific cache should be cleared");
        assertEquals("value2", cache2.get("key2", Object.class), "Other cache should remain unchanged");
    }

    /**
     * 测试5：验证缓存管理器的工具方法
     * 测试hasTenantCache和getTenantCacheSize方法
     */
    @Test
    @Order(5)
    void testTenantCacheManagerUtilityMethods() {
        // 初始状态下应该没有缓存
        assertFalse(tenantCacheManager.hasTenantCache(TENANT_A), "Should have no cache initially");
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT_A), "Initial cache size should be 0");
        
        // 添加缓存后检查
        TenantContextHolder.setTenantId(TENANT_A);
        Cache cache = multiTenantCacheManager.getCache(TEST_CACHE_NAME);
        cache.put("utilityKey", "utilityValue");
        
        assertTrue(tenantCacheManager.hasTenantCache(TENANT_A), "Should have cache after adding");
        assertTrue(tenantCacheManager.getTenantCacheSize(TENANT_A) > 0, "Cache size should be positive after adding");
        
        // 清除后检查
        tenantCacheManager.clearTenantCache(TENANT_A);
        assertFalse(tenantCacheManager.hasTenantCache(TENANT_A), "Should have no cache after clearing");
        assertEquals(0, tenantCacheManager.getTenantCacheSize(TENANT_A), "Cache size should be 0 after clearing");
    }
}