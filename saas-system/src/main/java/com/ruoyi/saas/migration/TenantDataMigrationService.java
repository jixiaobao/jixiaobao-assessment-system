package com.ruoyi.saas.migration;

import java.util.Map;
import java.util.Set;

/**
 * 租户数据迁移服务接口
 * 定义数据迁移的核心功能，包括迁移执行、验证和回滚
 * 
 * @author ruoyi
 */
public interface TenantDataMigrationService {

    /**
     * 执行租户数据迁移
     * @param tenantId 租户ID
     * @param migrationPlan 迁移计划配置
     * @return 迁移结果
     */
    MigrationResult migrateTenantData(String tenantId, MigrationPlan migrationPlan);

    /**
     * 批量执行多租户数据迁移
     * @param tenantIds 租户ID集合
     * @param migrationPlan 迁移计划配置
     * @return 租户ID到迁移结果的映射
     */
    Map<String, MigrationResult> migrateMultipleTenants(Set<String> tenantIds, MigrationPlan migrationPlan);

    /**
     * 验证迁移结果
     * @param migrationRecord 迁移记录
     * @return 验证结果
     */
    MigrationValidationResult validateMigration(MigrationRecord migrationRecord);

    /**
     * 回滚迁移操作
     * @param migrationId 迁移ID
     * @return 回滚结果
     */
    RollbackResult rollbackMigration(String migrationId);

    /**
     * 获取迁移任务状态
     * @param migrationId 迁移ID
     * @return 迁移任务状态
     */
    MigrationStatus getMigrationStatus(String migrationId);

    /**
     * 生成迁移报告（基于已有的迁移结果）
     *
     * @param migrationId 迁移ID
     * @return 迁移结果（作为报告）
     */
    MigrationResult generateMigrationReport(String migrationId);
}