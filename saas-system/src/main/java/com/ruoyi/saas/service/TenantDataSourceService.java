package com.ruoyi.saas.service;
import javax.sql.DataSource;
import java.util.Map;

/**
 * 租户数据源服务接口
 * 用于管理和加载不同租户的数据源配置
 * 
 * @author ruoyi
 */
public interface TenantDataSourceService {
    
    /**
     * 加载所有租户的数据源
     * @return 租户ID到数据源的映射
     */
    Map<String, DataSource> loadTenantDataSources();
    
    /**
     * 为指定租户创建数据源
     * @param tenantId 租户ID
     * @return 创建的数据源
     */
    DataSource createTenantDataSource(String tenantId);
    
    /**
     * 刷新租户数据源
     * @param tenantId 租户ID
     */
    void refreshTenantDataSource(String tenantId);
    
    /**
     * 移除租户数据源
     * @param tenantId 租户ID
     */
    void removeTenantDataSource(String tenantId);
}