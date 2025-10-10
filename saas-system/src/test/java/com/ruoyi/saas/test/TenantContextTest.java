package com.ruoyi.saas.test;

import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户上下文管理单元测试
 * 测试TenantContextHolder的核心功能
 */
public class TenantContextTest {

    private static final Logger logger = LoggerFactory.getLogger(TenantContextTest.class);

    @BeforeEach
    public void setUp() {
        // 测试前清理租户上下文，确保测试环境干净
        TenantContextHolder.clear();
    }

    @AfterEach
    public void tearDown() {
        // 测试后清理租户上下文，防止测试间相互影响
        TenantContextHolder.clear();
    }

    /**
     * 测试租户ID的设置和获取功能
     */
    @Test
    public void testSetAndGetTenantId() {
        logger.info("执行测试：testSetAndGetTenantId");
        
        // 设置租户ID
        String testTenantId = "test-tenant-001";
        TenantContextHolder.setTenantId(testTenantId);
        
        // 验证租户ID被正确设置
        assertEquals(testTenantId, TenantContextHolder.getTenantId(), "租户ID设置和获取不一致");
        assertTrue(TenantContextHolder.hasTenantId(), "设置租户ID后hasTenantId应返回true");
        
        // 测试不同的租户ID
        String anotherTenantId = "test-tenant-002";
        TenantContextHolder.setTenantId(anotherTenantId);
        assertEquals(anotherTenantId, TenantContextHolder.getTenantId(), "更新租户ID失败");
    }

    /**
     * 测试默认租户ID功能
     */
    @Test
    public void testDefaultTenantId() {
        logger.info("执行测试：testDefaultTenantId");
        
        // 未设置租户ID时
        assertNull(TenantContextHolder.getTenantId(), "初始状态下租户ID应为null");
        assertFalse(TenantContextHolder.hasTenantId(), "未设置租户ID时hasTenantId应返回false");
        
        // 获取默认租户ID
        String defaultTenantId = TenantContextHolder.getTenantIdOrDefault();
        assertEquals("master", defaultTenantId, "默认租户ID应为'master'");
        
        // 设置租户ID后再获取默认值
        TenantContextHolder.setTenantId("custom-tenant");
        assertEquals("custom-tenant", TenantContextHolder.getTenantIdOrDefault(), 
                     "设置租户ID后getTenantIdOrDefault应返回设置的值");
    }

    /**
     * 测试租户上下文清理功能
     */
    @Test
    public void testClearContext() {
        logger.info("执行测试：testClearContext");
        
        // 设置租户ID
        TenantContextHolder.setTenantId("tenant-to-clear");
        assertEquals("tenant-to-clear", TenantContextHolder.getTenantId(), "设置租户ID失败");
        
        // 清理上下文
        TenantContextHolder.clear();
        assertNull(TenantContextHolder.getTenantId(), "清理租户ID后应为null");
        assertFalse(TenantContextHolder.hasTenantId(), "清理租户ID后hasTenantId应返回false");
        assertEquals("master", TenantContextHolder.getTenantIdOrDefault(), "清理后默认租户ID应生效");
    }

    /**
     * 测试租户ID验证功能
     */
    @Test
    public void testTenantIdValidation() {
        logger.info("执行测试：testTenantIdValidation");
        
        // 测试有效租户ID格式
        assertTrue(TenantContextHolder.isValidTenantId("valid"), "简单字符串应为有效租户ID");
        assertTrue(TenantContextHolder.isValidTenantId("valid-tenant-123"), "带连字符和数字应为有效租户ID");
        assertTrue(TenantContextHolder.isValidTenantId("valid_tenant_123"), "带下划线和数字应为有效租户ID");
        
        // 测试无效租户ID格式
        assertFalse(TenantContextHolder.isValidTenantId(null), "null应为无效租户ID");
        assertFalse(TenantContextHolder.isValidTenantId(""), "空字符串应为无效租户ID");
        assertFalse(TenantContextHolder.isValidTenantId("invalid@tenant"), "带特殊字符应为无效租户ID");
        assertFalse(TenantContextHolder.isValidTenantId("invalid#tenant"), "带特殊字符应为无效租户ID");
        
        // 测试超长租户ID
        StringBuilder longTenantId = new StringBuilder();
        for (int i = 0; i < 51; i++) {
            longTenantId.append("a");
        }
        assertFalse(TenantContextHolder.isValidTenantId(longTenantId.toString()), "超过50字符应为无效租户ID");
    }

    /**
     * 测试安全设置租户ID功能
     */
    @Test
    public void testSetTenantIdSafely() {
        logger.info("执行测试：testSetTenantIdSafely");
        
        // 安全设置有效租户ID
        TenantContextHolder.setTenantIdSafely("valid-tenant");
        assertEquals("valid-tenant", TenantContextHolder.getTenantId(), "安全设置有效租户ID失败");
        
        // 安全设置无效租户ID（应被忽略）
        TenantContextHolder.setTenantIdSafely("invalid@tenant");
        assertEquals("valid-tenant", TenantContextHolder.getTenantId(), "安全设置无效租户ID应被忽略");
        
        // 清理后安全设置null
        TenantContextHolder.clear();
        TenantContextHolder.setTenantIdSafely(null);
        assertNull(TenantContextHolder.getTenantId(), "安全设置null应被忽略");
    }

    /**
     * 测试无效租户ID抛出异常
     */
    @Test
    public void testInvalidTenantIdThrowsException() {
        logger.info("执行测试：testInvalidTenantIdThrowsException");
        
        // 测试直接设置无效租户ID应抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            TenantContextHolder.setTenantId("invalid@tenant");
        }, "设置无效租户ID应抛出IllegalArgumentException");
    }

    /**
     * 测试上下文信息获取功能
     */
    @Test
    public void testGetContextInfo() {
        logger.info("执行测试：testGetContextInfo");
        
        // 获取无租户ID时的上下文信息
        String contextInfo1 = TenantContextHolder.getContextInfo();
        assertTrue(contextInfo1.contains("TenantContextHolder"), "上下文信息应包含类名");
        assertTrue(contextInfo1.contains("null"), "无租户ID时应包含null");
        assertTrue(contextInfo1.contains("hasTenantId=false"), "无租户ID时hasTenantId应为false");
        
        // 设置租户ID后获取上下文信息
        TenantContextHolder.setTenantId("test-context-info");
        String contextInfo2 = TenantContextHolder.getContextInfo();
        assertTrue(contextInfo2.contains("test-context-info"), "上下文信息应包含设置的租户ID");
        assertTrue(contextInfo2.contains("hasTenantId=true"), "有租户ID时hasTenantId应为true");
    }
}