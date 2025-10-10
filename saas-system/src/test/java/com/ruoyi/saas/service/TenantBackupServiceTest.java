package com.ruoyi.saas.service;

import com.ruoyi.saas.compliance.BackupPolicy;
import com.ruoyi.saas.compliance.TenantBackup;
import com.ruoyi.saas.context.TenantContextHolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 租户备份服务测试类
 * 验证备份和恢复功能的正确性
 */
@SpringBootTest
@ExtendWith(MockitoExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class TenantBackupServiceTest {
    
    @Autowired
    private ITenantBackupService backupService;
    
    private static final String TEST_TENANT_ID = "test-tenant-001";
    
    @BeforeEach
    void setUp() {
        // 设置租户上下文
        TenantContextHolder.setTenantId(TEST_TENANT_ID);
    }
    
    @Test
    void testManualBackup() throws Exception {
        // 执行手动备份
        String backupId = backupService.performManualBackup(
                TEST_TENANT_ID, 
                "Test Backup", 
                true, 
                "Test backup description"
        );
        
        assertNotNull(backupId, "Backup ID should not be null");
        
        // 等待备份完成（实际应用中应该使用异步回调或轮询）
        TimeUnit.SECONDS.sleep(2);
        
        // 检查备份状态
        TenantBackup backup = backupService.getBackupStatus(backupId);
        assertNotNull(backup, "Backup should exist");
        assertEquals(TenantBackup.BackupStatus.COMPLETED, backup.getStatus(), "Backup should be completed");
        assertEquals("Test Backup", backup.getBackupName(), "Backup name should match");
        assertEquals(TEST_TENANT_ID, backup.getTenantId(), "Tenant ID should match");
    }
    
    @Test
    void testBackupPolicyConfiguration() {
        // 创建并配置备份策略
        BackupPolicy policy = new BackupPolicy();
        policy.setTenantId(TEST_TENANT_ID);
        policy.setFrequency(BackupPolicy.BackupFrequency.DAILY);
        policy.setRetentionDays(30);
        policy.setEnabled(true);
        policy.setIncludeAttachments(true);
        policy.setBackupType(BackupPolicy.BackupType.FULL);
        
        boolean configured = backupService.configureBackupPolicy(policy);
        assertTrue(configured, "Backup policy should be configured successfully");
        
        // 获取并验证配置的策略
        BackupPolicy savedPolicy = backupService.getBackupPolicy(TEST_TENANT_ID);
        assertNotNull(savedPolicy, "Saved policy should not be null");
        assertEquals(BackupPolicy.BackupFrequency.DAILY, savedPolicy.getFrequency(), "Frequency should match");
        assertEquals(30, savedPolicy.getRetentionDays(), "Retention days should match");
        assertTrue(savedPolicy.isEnabled(), "Policy should be enabled");
    }
    
    @Test
    void testBackupListRetrieval() throws Exception {
        // 创建多个备份
        for (int i = 0; i < 3; i++) {
            backupService.performManualBackup(
                    TEST_TENANT_ID, 
                    "Backup " + i, 
                    false, 
                    "Backup test " + i
            );
        }
        
        // 等待备份完成
        TimeUnit.SECONDS.sleep(3);
        
        // 获取备份列表
        List<TenantBackup> backups = backupService.getTenantBackups(TEST_TENANT_ID);
        assertNotNull(backups, "Backup list should not be null");
        assertTrue(backups.size() >= 3, "Should have at least 3 backups");
        
        // 验证备份按时间倒序排序
        for (int i = 0; i < backups.size() - 1; i++) {
            assertTrue(
                backups.get(i).getBackupTime().isAfter(backups.get(i + 1).getBackupTime()) ||
                backups.get(i).getBackupTime().isEqual(backups.get(i + 1).getBackupTime()),
                "Backups should be sorted by time in descending order"
            );
        }
    }
    
    @Test
    void testBackupDeletion() throws Exception {
        // 创建备份
        String backupId = backupService.performManualBackup(
                TEST_TENANT_ID, 
                "Backup to delete", 
                false, 
                "This backup will be deleted"
        );
        
        // 等待备份完成
        TimeUnit.SECONDS.sleep(2);
        
        // 验证备份存在
        TenantBackup backup = backupService.getBackupStatus(backupId);
        assertNotNull(backup, "Backup should exist before deletion");
        
        // 删除备份
        boolean deleted = backupService.deleteBackup(backupId);
        assertTrue(deleted, "Backup should be deleted successfully");
        
        // 验证备份已删除
        TenantBackup deletedBackup = backupService.getBackupStatus(backupId);
        assertNull(deletedBackup, "Backup should be null after deletion");
    }
    
    @Test
    void testBackupIntegrityVerification() throws Exception {
        // 创建备份
        String backupId = backupService.performManualBackup(
                TEST_TENANT_ID, 
                "Backup for integrity check", 
                false, 
                "Integrity test backup"
        );
        
        // 等待备份完成
        TimeUnit.SECONDS.sleep(2);
        
        // 验证备份完整性
        boolean isIntegrityValid = backupService.verifyBackupIntegrity(backupId);
        assertTrue(isIntegrityValid, "Backup integrity should be valid");
        
        // 验证不存在的备份
        boolean nonExistentIntegrity = backupService.verifyBackupIntegrity("non-existent-backup-id");
        assertFalse(nonExistentIntegrity, "Non-existent backup integrity should be invalid");
    }
}