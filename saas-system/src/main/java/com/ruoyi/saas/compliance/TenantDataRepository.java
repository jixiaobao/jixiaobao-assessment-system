package com.ruoyi.saas.compliance;

import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 租户数据仓库接口
 * 提供对租户数据的访问和操作方法
 */
@Repository
public interface TenantDataRepository {
    
    /**
     * 获取指定租户的用户数据
     * @param tenantId 租户ID
     * @return 用户数据列表
     */
    List<?> getUserDataByTenantId(String tenantId);
    
    /**
     * 获取指定租户的业务数据
     * @param tenantId 租户ID
     * @return 业务数据列表
     */
    List<?> getBusinessDataByTenantId(String tenantId);
    
    /**
     * 获取指定租户的配置数据
     * @param tenantId 租户ID
     * @return 配置数据列表
     */
    List<?> getConfigurationDataByTenantId(String tenantId);
    
    /**
     * 删除指定租户的所有数据
     * @param tenantId 租户ID
     * @return 删除的数据条数
     */
    int deleteByTenantId(String tenantId);
}