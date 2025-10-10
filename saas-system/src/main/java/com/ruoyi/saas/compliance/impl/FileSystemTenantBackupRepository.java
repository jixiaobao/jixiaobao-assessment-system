package com.ruoyi.saas.compliance.impl;

import com.ruoyi.saas.compliance.TenantBackup;
import com.ruoyi.saas.compliance.TenantBackupRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 文件系统租户备份仓库实现
 * 基于内存和文件系统的简单实现，用于演示目的
 */
@Repository
public class FileSystemTenantBackupRepository implements TenantBackupRepository {
    private static final Logger logger = LoggerFactory.getLogger(FileSystemTenantBackupRepository.class);
    
    // 使用内存存储备份记录（实际应用中应使用数据库）
    private final Map<String, TenantBackup> backups = new ConcurrentHashMap<>();
    private final Map<String, List<TenantBackup>> tenantBackups = new ConcurrentHashMap<>();
    
    @Override
    public boolean createBackup(TenantBackup backup) {
        try {
            backups.put(backup.getId(), backup);
            
            // 添加到租户的备份列表
            tenantBackups.computeIfAbsent(backup.getTenantId(), k -> new ArrayList<>())
                        .add(backup);
            
            logger.info("Created backup record: {} for tenant: {}", backup.getId(), backup.getTenantId());
            return true;
        } catch (Exception e) {
            logger.error("Failed to create backup record", e);
            return false;
        }
    }
    
    @Override
    public boolean updateBackupStatus(String backupId, TenantBackup.BackupStatus status) {
        TenantBackup backup = backups.get(backupId);
        if (backup != null) {
            backup.setStatus(status);
            logger.info("Updated backup status: {} to {} for tenant: {}", 
                        backupId, status, backup.getTenantId());
            return true;
        }
        return false;
    }
    
    @Override
    public Optional<TenantBackup> getBackupById(String backupId) {
        return Optional.ofNullable(backups.get(backupId));
    }
    
    @Override
    public List<TenantBackup> getBackupsByTenantId(String tenantId) {
        List<TenantBackup> tenantBackupList = tenantBackups.get(tenantId);
        if (tenantBackupList == null) {
            return Collections.emptyList();
        }
        
        // 按备份时间倒序排序
        List<TenantBackup> sortedBackups = new ArrayList<>(tenantBackupList);
        sortedBackups.sort((b1, b2) -> b2.getBackupTime().compareTo(b1.getBackupTime()));
        
        return sortedBackups;
    }
    
    @Override
    public Optional<TenantBackup> getLatestBackupByTenantId(String tenantId) {
        List<TenantBackup> tenantBackupList = tenantBackups.get(tenantId);
        if (tenantBackupList == null || tenantBackupList.isEmpty()) {
            return Optional.empty();
        }
        
        // 找到最新的备份
        return tenantBackupList.stream()
                .filter(b -> b.getStatus() == TenantBackup.BackupStatus.COMPLETED)
                .max(Comparator.comparing(TenantBackup::getBackupTime));
    }
    
    @Override
    public boolean deleteBackup(String backupId) {
        TenantBackup backup = backups.remove(backupId);
        if (backup != null) {
            // 从租户的备份列表中移除
            List<TenantBackup> tenantBackupList = tenantBackups.get(backup.getTenantId());
            if (tenantBackupList != null) {
                tenantBackupList.removeIf(b -> b.getId().equals(backupId));
                
                // 如果租户没有备份了，移除租户条目
                if (tenantBackupList.isEmpty()) {
                    tenantBackups.remove(backup.getTenantId());
                }
            }
            
            logger.info("Deleted backup record: {} for tenant: {}", backupId, backup.getTenantId());
            return true;
        }
        return false;
    }
    
    @Override
    public int deleteOldBackups(int retentionDays) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(retentionDays);
        int deletedCount = 0;
        
        // 查找过期的备份
        List<String> expiredBackupIds = new ArrayList<>();
        
        for (Map.Entry<String, TenantBackup> entry : backups.entrySet()) {
            TenantBackup backup = entry.getValue();
            if (backup.getBackupTime().isBefore(cutoffDate) && 
                backup.getStatus() == TenantBackup.BackupStatus.COMPLETED) {
                expiredBackupIds.add(entry.getKey());
            }
        }
        
        // 删除过期备份
        for (String backupId : expiredBackupIds) {
            if (deleteBackup(backupId)) {
                deletedCount++;
            }
        }
        
        logger.info("Deleted {} expired backups older than {} days", deletedCount, retentionDays);
        return deletedCount;
    }
    
    @Override
    public boolean backupFileExists(String backupPath) {
        if (backupPath == null) {
            return false;
        }
        
        try {
            return Files.exists(Paths.get(backupPath));
        } catch (Exception e) {
            logger.error("Error checking backup file existence: {}", backupPath, e);
            return false;
        }
    }
}