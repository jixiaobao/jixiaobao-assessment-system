package com.ruoyi.saas.service;

import com.ruoyi.saas.compliance.BackupPolicy;
import com.ruoyi.saas.compliance.TenantBackup;

import java.util.List;

/**
 * 租户备份服务接口
 * 定义租户数据备份和恢复的核心功能
 */
public interface ITenantBackupService {
    
    /**
     * 执行手动备份
     * @param tenantId 租户ID
     * @param backupName 备份名称
     * @param includeAttachments 是否包含附件
     * @param remark 备注
     * @return 备份任务ID
     */
    String performManualBackup(String tenantId, String backupName, boolean includeAttachments, String remark);
    
    /**
     * 执行自动备份
     * @param tenantId 租户ID
     * @return 备份任务ID
     */
    String performAutoBackup(String tenantId);
    
    /**
     * 恢复租户数据
     * @param backupId 备份ID
     * @param targetTenantId 目标租户ID（可选，用于跨租户恢复）
     * @return 恢复任务ID
     */
    String restoreFromBackup(String backupId, String targetTenantId);
    
    /**
     * 获取备份状态
     * @param backupId 备份ID
     * @return 备份对象
     */
    TenantBackup getBackupStatus(String backupId);
    
    /**
     * 获取租户的所有备份记录
     * @param tenantId 租户ID
     * @return 备份记录列表
     */
    List<TenantBackup> getTenantBackups(String tenantId);
    
    /**
     * 删除指定备份
     * @param backupId 备份ID
     * @return 删除成功返回true，否则返回false
     */
    boolean deleteBackup(String backupId);
    
    /**
     * 配置备份策略
     * @param policy 备份策略
     * @return 配置成功返回true，否则返回false
     */
    boolean configureBackupPolicy(BackupPolicy policy);
    
    /**
     * 获取租户的备份策略
     * @param tenantId 租户ID
     * @return 备份策略
     */
    BackupPolicy getBackupPolicy(String tenantId);
    
    /**
     * 清理过期备份
     * @return 清理的备份数量
     */
    int cleanupExpiredBackups();
    
    /**
     * 验证备份文件完整性
     * @param backupId 备份ID
     * @return 验证结果
     */
    boolean verifyBackupIntegrity(String backupId);
}