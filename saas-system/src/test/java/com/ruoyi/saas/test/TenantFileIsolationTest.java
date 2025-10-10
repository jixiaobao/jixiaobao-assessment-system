package com.ruoyi.saas.test;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.utils.TenantFileUploadUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户文件存储隔离测试
 */
public class TenantFileIsolationTest {

    private static final String TENANT_PATH_PREFIX = "tenant_";

    @BeforeEach
    public void setUp() {
        // 清理测试环境
        TenantContextHolder.clearTenantId();
    }

    @Test
    public void testTenantFileIsolation() {
        // 测试文件路径中应包含租户标识
        String tenantId = "tenant1";
        String baseDir = "D:" + File.separator + "uploads";
        String expectedPath = baseDir + File.separator + TENANT_PATH_PREFIX + tenantId;
        
        String actualPath = TenantFileUploadUtils.getTenantRootDir(baseDir, tenantId);
        assertTrue(actualPath.contains(TENANT_PATH_PREFIX + tenantId), "文件路径应包含租户标识");
        assertEquals(expectedPath, actualPath, "租户根目录路径构建错误");
    }

    @Test
    public void testExtractTenantIdFromPath() {
        // 测试标准格式提取租户ID
        String path1 = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant1" + File.separator + "file.txt";
        assertEquals("tenant1", TenantFileUploadUtils.extractTenantIdFromPath(path1));
        
        // 测试嵌套路径提取租户ID
        String path2 = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant2" + File.separator + "2024" + File.separator + "01" + File.separator + "file.txt";
        assertEquals("tenant2", TenantFileUploadUtils.extractTenantIdFromPath(path2));
        
        // 测试无租户ID的路径
        String path3 = "D:" + File.separator + "uploads" + File.separator + "file.txt";
        assertNull(TenantFileUploadUtils.extractTenantIdFromPath(path3));
        
        // 测试null路径
        assertNull(TenantFileUploadUtils.extractTenantIdFromPath(null));
    }

    @Test
    public void testValidateFileAccess() {
        // 测试有效的租户访问
        String tenant1FilePath = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant1" + File.separator + "file.txt";
        assertTrue(TenantFileUploadUtils.validateFileAccess(tenant1FilePath, "tenant1"), "租户应该可以访问自己的文件");
        
        // 测试跨租户访问
        assertFalse(TenantFileUploadUtils.validateFileAccess(tenant1FilePath, "tenant2"), "租户不应该可以访问其他租户的文件");
        
        // 测试没有租户标识的文件
        String noTenantFilePath = "D:" + File.separator + "uploads" + File.separator + "direct" + File.separator + "file.txt";
        assertFalse(TenantFileUploadUtils.validateFileAccess(noTenantFilePath, "tenant1"), "没有租户标识的文件应该拒绝访问");
    }

    @Test
    public void testEmptyTenantIdHandling() {
        // 测试空的文件路径 - 应该返回false
        assertFalse(TenantFileUploadUtils.validateFileAccess(null, "tenant1"), "空文件路径应该返回false");
        
        // 测试无效租户ID格式 - 应该返回false
        String invalidPath = "D:" + File.separator + "uploads" + File.separator + "invalid_format" + File.separator + "test.txt";
        assertFalse(TenantFileUploadUtils.validateFileAccess(invalidPath, "tenant1"), "无效租户ID格式应该返回false");
    }

    @Test
    public void testBatchFileProcessingIsolation() {
        List<String> filePaths = Arrays.asList(
            "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant1" + File.separator + "file1.txt",
            "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant1" + File.separator + "file2.txt",
            "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant2" + File.separator + "file3.txt",
            "D:" + File.separator + "uploads" + File.separator + "no_tenant" + File.separator + "file4.txt"
        );
        
        String currentTenantId = "tenant1";
        
        // 验证租户只能访问自己的文件
        for (String filePath : filePaths) {
            boolean shouldHaveAccess = filePath.contains(TENANT_PATH_PREFIX + "tenant1" + File.separator);
            assertEquals(shouldHaveAccess, TenantFileUploadUtils.validateFileAccess(filePath, currentTenantId), 
                "文件访问权限验证失败: " + filePath);
        }
    }

    @Test
    public void testMasterTenantIsolation() {
        // 创建一个路径，包含master租户标识
        String masterFilePath = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "master" + File.separator + "config.txt";
        
        // 测试master租户ID提取
        String extractedTenantId = TenantFileUploadUtils.extractTenantIdFromPath(masterFilePath);
        assertEquals("master", extractedTenantId, "应该成功提取master租户ID");
        
        // 测试master租户只能访问自己的文件
        assertTrue(TenantFileUploadUtils.validateFileAccess(masterFilePath, "master"), "master租户应该可以访问自己的文件");
        assertFalse(TenantFileUploadUtils.validateFileAccess(masterFilePath, "tenant1"), "普通租户不应该可以访问master租户的文件");
    }

    @Test
    public void testTenantCanOnlyAccessOwnFiles() {
        // 创建不同租户的文件路径
        String tenant1File = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant1" + File.separator + "file.txt";
        String tenant2File = "D:" + File.separator + "uploads" + File.separator + TENANT_PATH_PREFIX + "tenant2" + File.separator + "file.txt";
        
        // 验证租户只能访问自己的文件
        assertTrue(TenantFileUploadUtils.validateFileAccess(tenant1File, "tenant1"), "租户应该可以访问自己的文件");
        assertFalse(TenantFileUploadUtils.validateFileAccess(tenant2File, "tenant1"), "租户不应该可以访问其他租户的文件");
        
        assertTrue(TenantFileUploadUtils.validateFileAccess(tenant2File, "tenant2"), "租户应该可以访问自己的文件");
        assertFalse(TenantFileUploadUtils.validateFileAccess(tenant1File, "tenant2"), "租户不应该可以访问其他租户的文件");
    }
}