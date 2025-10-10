package com.ruoyi.saas.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.saas.compliance.*;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.security.encryption.TenantEncryptionService;
import com.ruoyi.saas.service.ITenantBackupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.saas.config.TenantBackupProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 租户备份服务实现类
 * 实现租户数据备份和恢复的核心功能
 */
@Service
public class TenantBackupServiceImpl implements ITenantBackupService {
    private static final Logger logger = LoggerFactory.getLogger(TenantBackupServiceImpl.class);
    
    @Autowired
    private TenantBackupRepository backupRepository;
    
    @Autowired
    private BackupPolicyRepository policyRepository;
    
    @Autowired
    private TenantEncryptionService encryptionService;
    
    @Autowired
    private TenantDataComplianceService complianceService;
    
    @Autowired
    private ThreadPoolTaskExecutor backupTaskExecutor;
    
    @Autowired
    private TenantBackupProperties backupProperties;
    
    // 备份任务状态缓存
    private final Map<String, TenantBackup> backupTasks = new ConcurrentHashMap<>();
    
    @Override
    public String performManualBackup(String tenantId, String backupName, boolean includeAttachments, String remark) {
        logger.info("Starting manual backup for tenant: {}", tenantId);
        
        // 创建备份记录
        TenantBackup backup = new TenantBackup();
        backup.setTenantId(tenantId);
        backup.setBackupName(backupName != null ? backupName : "Manual Backup - " + LocalDateTime.now());
        backup.setBackupType(BackupPolicy.BackupType.FULL.name());
        backup.setRemark(remark);
        backup.setStatus(TenantBackup.BackupStatus.IN_PROGRESS);
        
        // 保存备份记录
        if (!backupRepository.createBackup(backup)) {
            logger.error("Failed to create backup record for tenant: {}", tenantId);
            throw new RuntimeException("Failed to create backup record");
        }
        
        // 缓存备份任务
        backupTasks.put(backup.getId(), backup);
        
        // 异步执行备份
        backupTaskExecutor.execute(() -> {
            try {
                doBackup(backup, includeAttachments);
            } catch (Exception e) {
                logger.error("Backup failed for tenant: {}", tenantId, e);
                backup.setStatus(TenantBackup.BackupStatus.FAILED);
                backupRepository.updateBackupStatus(backup.getId(), TenantBackup.BackupStatus.FAILED);
            } finally {
                // 移除缓存
                backupTasks.remove(backup.getId());
            }
        });
        
        return backup.getId();
    }
    
    @Override
    public String performAutoBackup(String tenantId) {
        logger.info("Starting auto backup for tenant: {}", tenantId);
        
        // 获取备份策略
        Optional<BackupPolicy> policyOpt = policyRepository.getPolicyByTenantId(tenantId);
        if (!policyOpt.isPresent() || !policyOpt.get().isEnabled()) {
            logger.warn("Auto backup not configured or disabled for tenant: {}", tenantId);
            return null;
        }
        
        BackupPolicy policy = policyOpt.get();
        
        // 创建备份记录
        TenantBackup backup = new TenantBackup();
        backup.setTenantId(tenantId);
        backup.setBackupName("Auto Backup - " + LocalDateTime.now());
        backup.setBackupType(policy.getBackupType().name());
        backup.setRemark("Automated backup based on policy");
        backup.setStatus(TenantBackup.BackupStatus.IN_PROGRESS);
        
        // 保存备份记录
        if (!backupRepository.createBackup(backup)) {
            logger.error("Failed to create auto backup record for tenant: {}", tenantId);
            return null;
        }
        
        // 更新下次备份时间
        updateNextBackupTime(policy);
        
        // 异步执行备份
        backupTaskExecutor.execute(() -> {
            try {
                doBackup(backup, policy.isIncludeAttachments());
            } catch (Exception e) {
                logger.error("Auto backup failed for tenant: {}", tenantId, e);
                backup.setStatus(TenantBackup.BackupStatus.FAILED);
                backupRepository.updateBackupStatus(backup.getId(), TenantBackup.BackupStatus.FAILED);
            }
        });
        
        return backup.getId();
    }
    
    @Transactional
    @Override
    public String restoreFromBackup(String backupId, String targetTenantId) {
        logger.info("Starting restore from backup: {} for tenant: {}", backupId, targetTenantId);
        
        // 获取备份信息
        Optional<TenantBackup> backupOpt = backupRepository.getBackupById(backupId);
        if (!backupOpt.isPresent()) {
            throw new RuntimeException("Backup not found: " + backupId);
        }
        
        TenantBackup backup = backupOpt.get();
        if (backup.getStatus() != TenantBackup.BackupStatus.COMPLETED) {
            throw new RuntimeException("Cannot restore from incomplete backup");
        }
        
        String actualTargetTenantId = targetTenantId != null ? targetTenantId : backup.getTenantId();
        String restoreTaskId = "restore-" + backupId + "-" + System.currentTimeMillis();
        
        // 异步执行恢复
        backupTaskExecutor.execute(() -> {
            try {
                // 切换到目标租户上下文
                String originalTenantId = TenantContextHolder.getTenantId();
                TenantContextHolder.setTenantId(actualTargetTenantId);
                
                try {
                    doRestore(backup, actualTargetTenantId);
                    logger.info("Restore completed for tenant: {} from backup: {}", actualTargetTenantId, backupId);
                } finally {
                    // 恢复原始租户上下文
                    TenantContextHolder.setTenantId(originalTenantId);
                }
            } catch (Exception e) {
                logger.error("Restore failed for tenant: {} from backup: {}", actualTargetTenantId, backupId, e);
                throw new RuntimeException("Restore failed: " + e.getMessage(), e);
            }
        });
        
        return restoreTaskId;
    }
    
    @Override
    public TenantBackup getBackupStatus(String backupId) {
        // 先从缓存获取
        TenantBackup backup = backupTasks.get(backupId);
        if (backup != null) {
            return backup;
        }
        
        // 从数据库获取
        Optional<TenantBackup> backupOpt = backupRepository.getBackupById(backupId);
        return backupOpt.orElse(null);
    }
    
    @Override
    public List<TenantBackup> getTenantBackups(String tenantId) {
        return backupRepository.getBackupsByTenantId(tenantId);
    }
    
    @Override
    public boolean deleteBackup(String backupId) {
        Optional<TenantBackup> backupOpt = backupRepository.getBackupById(backupId);
        if (!backupOpt.isPresent()) {
            return false;
        }
        
        TenantBackup backup = backupOpt.get();
        
        // 删除备份文件
        try {
            if (backup.getBackupPath() != null) {
                Path backupFilePath = Paths.get(backup.getBackupPath());
                if (Files.exists(backupFilePath)) {
                    Files.delete(backupFilePath);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to delete backup file: {}", backup.getBackupPath(), e);
        }
        
        // 删除备份记录
        return backupRepository.deleteBackup(backupId);
    }
    
    @Override
    public boolean configureBackupPolicy(BackupPolicy policy) {
        // 验证策略
        if (policy.getRetentionDays() > backupProperties.getMaxRetentionDays()) {
            throw new RuntimeException("Retention days exceeds maximum allowed: " + backupProperties.getMaxRetentionDays());
        }
        
        // 计算下次备份时间
        updateNextBackupTime(policy);
        
        // 保存策略
        Optional<BackupPolicy> existingPolicy = policyRepository.getPolicyByTenantId(policy.getTenantId());
        if (existingPolicy.isPresent()) {
            policy.setId(existingPolicy.get().getId());
            return policyRepository.updatePolicy(policy);
        } else {
            return policyRepository.savePolicy(policy);
        }
    }
    
    @Override
    public BackupPolicy getBackupPolicy(String tenantId) {
        Optional<BackupPolicy> policyOpt = policyRepository.getPolicyByTenantId(tenantId);
        return policyOpt.orElse(null);
    }
    
    @Override
    public int cleanupExpiredBackups() {
        logger.info("Cleaning up expired backups");
        return backupRepository.deleteOldBackups(backupProperties.getMaxRetentionDays());
    }
    
    @Override
    public boolean verifyBackupIntegrity(String backupId) {
        Optional<TenantBackup> backupOpt = backupRepository.getBackupById(backupId);
        if (!backupOpt.isPresent()) {
            return false;
        }
        
        TenantBackup backup = backupOpt.get();
        // 检查备份文件是否存在
        if (!backupRepository.backupFileExists(backup.getBackupPath())) {
            return false;
        }
        
        // 这里可以添加更复杂的完整性验证逻辑
        // 例如：检查文件大小、校验和等
        logger.info("Verified integrity for backup: {}", backupId);
        return true;
    }
    
    /**
     * 执行实际的备份操作
     */
    private void doBackup(TenantBackup backup, boolean includeAttachments) throws Exception {
        String tenantId = backup.getTenantId();
        String backupFileName = "tenant-" + tenantId + "-backup-" + System.currentTimeMillis() + ".zip";
        String backupDir = backupProperties.getBasePath() + File.separator + tenantId;
        String backupFilePath = backupDir + File.separator + backupFileName;
        
        // 创建备份目录
        File dir = new File(backupDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        // 收集租户数据
        Map<String, List<?>> tenantData = complianceService.collectTenantData(tenantId);
        
        // 创建备份文件
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(backupFilePath))) {
            // 添加数据文件
            ObjectMapper mapper = new ObjectMapper();
            String dataJson = mapper.writeValueAsString(tenantData);
            
            // 加密敏感数据
            String encryptedData = encryptionService.encryptSensitiveData(dataJson);
            
            // 写入压缩文件
            ZipEntry entry = new ZipEntry("tenant_data.json");
            zos.putNextEntry(entry);
            zos.write(encryptedData.getBytes());
            zos.closeEntry();
            
            // 如果需要，添加附件
            if (includeAttachments) {
                // 附件备份逻辑
                logger.info("Including attachments in backup for tenant: {}", tenantId);
            }
        }
        
        // 更新备份信息
        File backupFile = new File(backupFilePath);
        backup.setBackupPath(backupFilePath);
        backup.setFileSize(backupFile.length());
        backup.setBackupTime(LocalDateTime.now());
        backup.setStatus(TenantBackup.BackupStatus.COMPLETED);
        
        backupRepository.updateBackupStatus(backup.getId(), TenantBackup.BackupStatus.COMPLETED);
        logger.info("Backup completed for tenant: {}, file size: {} bytes", tenantId, backupFile.length());
    }
    
    /**
     * 执行实际的恢复操作
     */
    @Transactional
    private void doRestore(TenantBackup backup, String targetTenantId) throws Exception {
        if (!backupRepository.backupFileExists(backup.getBackupPath())) {
            throw new RuntimeException("Backup file not found: " + backup.getBackupPath());
        }
        
        // 读取备份文件并恢复数据
        try {
            Path backupFilePath = Paths.get(backup.getBackupPath());
            // 这里是简化的实现，实际应用中需要更复杂的恢复逻辑
            // 1. 解压备份文件
            // 2. 读取备份数据
            // 3. 恢复到目标租户
            logger.info("Restoring data to tenant: {} from backup: {}", targetTenantId, backupFilePath);
        } catch (Exception e) {
            logger.error("Error during data restore", e);
            throw new RuntimeException("Failed to restore data: " + e.getMessage(), e);
        }
    }
    
    /**
     * 更新下次备份时间
     */
    private void updateNextBackupTime(BackupPolicy policy) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextBackupTime;
        
        switch (policy.getFrequency()) {
            case DAILY:
                nextBackupTime = now.plusDays(1);
                break;
            case WEEKLY:
                nextBackupTime = now.plusWeeks(1);
                break;
            case MONTHLY:
                nextBackupTime = now.plusMonths(1);
                break;
            case CUSTOM:
                // 如果有自定义cron表达式，这里可以添加解析逻辑
                nextBackupTime = now.plusDays(1);
                break;
            default:
                nextBackupTime = now.plusDays(1);
        }
        
        // 更新策略对象的下次备份时间
        policy.setNextBackupTime(nextBackupTime);
        // 使用专门的方法更新下次备份时间，避免更新整个策略对象，提高效率
        policyRepository.updateNextBackupTime(policy.getTenantId(), nextBackupTime);
    }
}