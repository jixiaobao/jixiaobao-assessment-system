package com.ruoyi.saas.compliance;

import java.util.Optional;

/**
 * 备份策略仓库接口
 * 提供对备份策略的存储和检索功能
 */
public interface BackupPolicyRepository {
    
    /**
     * 保存备份策略
     * @param policy 备份策略对象
     * @return 保存成功返回true，否则返回false
     */
    boolean savePolicy(BackupPolicy policy);
    
    /**
     * 更新备份策略
     * @param policy 备份策略对象
     * @return 更新成功返回true，否则返回false
     */
    boolean updatePolicy(BackupPolicy policy);
    
    /**
     * 获取指定租户的备份策略
     * @param tenantId 租户ID
     * @return 备份策略对象，不存在则返回空
     */
    Optional<BackupPolicy> getPolicyByTenantId(String tenantId);
    
    /**
     * 删除指定租户的备份策略
     * @param tenantId 租户ID
     * @return 删除成功返回true，否则返回false
     */
    boolean deletePolicyByTenantId(String tenantId);
    
    /**
     * 更新下一次备份时间
     * @param tenantId 租户ID
     * @param nextBackupTime 下一次备份时间
     * @return 更新成功返回true，否则返回false
     */
    boolean updateNextBackupTime(String tenantId, java.time.LocalDateTime nextBackupTime);
    
    /**
     * 启用或禁用备份策略
     * @param tenantId 租户ID
     * @param enabled 是否启用
     * @return 更新成功返回true，否则返回false
     */
    boolean enablePolicy(String tenantId, boolean enabled);
}