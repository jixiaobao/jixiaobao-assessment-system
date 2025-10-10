package com.ruoyi.saas.compliance;

import java.util.List;
import java.util.Optional;

/**
 * 租户备份仓库接口
 * 提供对租户备份数据的存储和检索功能
 */
public interface TenantBackupRepository {
    
    /**
     * 创建租户备份记录
     * @param backup 备份对象
     * @return 创建成功返回true，否则返回false
     */
    boolean createBackup(TenantBackup backup);
    
    /**
     * 更新备份状态
     * @param backupId 备份ID
     * @param status 新状态
     * @return 更新成功返回true，否则返回false
     */
    boolean updateBackupStatus(String backupId, TenantBackup.BackupStatus status);
    
    /**
     * 获取指定备份ID的备份记录
     * @param backupId 备份ID
     * @return 备份对象，不存在则返回空
     */
    Optional<TenantBackup> getBackupById(String backupId);
    
    /**
     * 获取指定租户的所有备份记录
     * @param tenantId 租户ID
     * @return 备份记录列表
     */
    List<TenantBackup> getBackupsByTenantId(String tenantId);
    
    /**
     * 获取指定租户的最新备份记录
     * @param tenantId 租户ID
     * @return 最新备份记录，不存在则返回空
     */
    Optional<TenantBackup> getLatestBackupByTenantId(String tenantId);
    
    /**
     * 删除指定备份
     * @param backupId 备份ID
     * @return 删除成功返回true，否则返回false
     */
    boolean deleteBackup(String backupId);
    
    /**
     * 批量删除超过保留天数的备份
     * @param retentionDays 保留天数
     * @return 删除的备份数量
     */
    int deleteOldBackups(int retentionDays);
    
    /**
     * 检查备份文件是否存在
     * @param backupPath 备份文件路径
     * @return 存在返回true，否则返回false
     */
    boolean backupFileExists(String backupPath);
}