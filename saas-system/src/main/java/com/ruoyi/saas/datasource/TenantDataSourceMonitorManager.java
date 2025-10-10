package com.ruoyi.saas.datasource;

import com.alibaba.druid.pool.DruidDataSource;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.service.TenantDataSourceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户数据源监控管理器
 * 负责管理和注册所有租户数据源到Druid监控系统
 * 
 * @author ruoyi
 */
@Component
public class TenantDataSourceMonitorManager implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TenantDataSourceMonitorManager.class);
    
    @Autowired
    private SaasProperties saasProperties;
    
    // 数据源名称到数据源实例的映射
    private static final Map<String, DruidDataSource> DATA_SOURCE_MAP = new ConcurrentHashMap<>();
    
    @Autowired
    private TenantDataSourceService tenantDataSourceService;
    
    /**
     * 应用启动时注册现有的租户数据源
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("开始注册租户数据源到Druid监控系统");
        
        // 获取所有租户数据源并注册
        Map<String, DataSource> tenantDataSources = tenantDataSourceService.loadTenantDataSources();
        for (Map.Entry<String, DataSource> entry : tenantDataSources.entrySet()) {
            registerTenantDataSource(entry.getKey(), entry.getValue());
        }
        
        log.info("租户数据源注册完成，共注册 {} 个数据源", DATA_SOURCE_MAP.size());
    }
    
    /**
     * 注册租户数据源到监控系统
     * 
     * @param tenantId 租户ID
     * @param dataSource 数据源实例
     */
    public void registerTenantDataSource(String tenantId, DataSource dataSource) {
        if ((saasProperties.getPhase() >= 3 || saasProperties.isEnabled()) && dataSource instanceof DruidDataSource) {
            DruidDataSource druidDataSource = (DruidDataSource) dataSource;
            String dataSourceName = buildDataSourceName(tenantId);
            
            // 设置数据源名称
            druidDataSource.setName(dataSourceName);
            
            // 注册到监控系统
            DATA_SOURCE_MAP.put(dataSourceName, druidDataSource);
            
            log.debug("注册租户数据源: {}, 数据源名称: {}", tenantId, dataSourceName);
        }
    }
    
    /**
     * 从监控系统中注销租户数据源
     * 
     * @param tenantId 租户ID
     */
    public void unregisterTenantDataSource(String tenantId) {
        if (saasProperties.getPhase() >= 3 || saasProperties.isEnabled()) {
            String dataSourceName = buildDataSourceName(tenantId);
            DruidDataSource removed = DATA_SOURCE_MAP.remove(dataSourceName);
            
            if (removed != null) {
                log.debug("注销租户数据源: {}, 数据源名称: {}", tenantId, dataSourceName);
            }
        }
    }
    
    /**
     * 获取租户数据源
     * 
     * @param tenantId 租户ID
     * @return DruidDataSource实例
     */
    public DruidDataSource getTenantDataSource(String tenantId) {
        String dataSourceName = buildDataSourceName(tenantId);
        return DATA_SOURCE_MAP.get(dataSourceName);
    }
    
    /**
     * 构建租户数据源名称
     * 
     * @param tenantId 租户ID
     * @return 数据源名称
     */
    private String buildDataSourceName(String tenantId) {
        return "druidDataSource_" + tenantId;
    }
    
    /**
     * 获取所有注册的数据源
     * 
     * @return 数据源名称到实例的映射
     */
    public Map<String, DruidDataSource> getAllDataSources() {
        return new ConcurrentHashMap<>(DATA_SOURCE_MAP);
    }
}