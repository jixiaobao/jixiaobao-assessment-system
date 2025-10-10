package com.ruoyi.saas.monitoring;

/**
 * 租户恢复服务接口
 * 负责处理系统崩溃后的事务恢复工作
 */
public interface TenantRecoveryService {

    /**
     * 回滚所有未完成的事务
     * 当系统崩溃时，需要将所有标记为进行中的事务进行回滚，以确保数据一致性
     */
    void rollbackIncompleteTransactions();

    /**
     * 恢复指定租户的事务数据
     * @param tenantId 租户ID
     */
    void recoverTenantTransactions(Long tenantId);

    /**
     * 检查并修复数据库完整性
     * 执行数据库一致性检查，修复可能的损坏
     */
    void checkAndRepairDatabaseIntegrity();

    /**
     * 获取当前需要恢复的事务数量
     * @return 需要恢复的事务数量
     */
    int getPendingRecoveryTransactionCount();
}