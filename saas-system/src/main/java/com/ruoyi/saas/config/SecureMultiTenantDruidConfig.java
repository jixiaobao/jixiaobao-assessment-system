package com.ruoyi.saas.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.ruoyi.saas.datasource.SecureTenantRoutingDataSource;
import com.ruoyi.saas.datasource.TenantAwareConnectionValidator;
import com.ruoyi.saas.service.TenantDataSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 安全的多租户Druid数据源配置
 * 实现租户数据源的隔离和连接验证
 * 为培训记录管理模块和其他业务模块提供数据隔离支持
 * 
 * @author ruoyi
 */
// 只有当spring.saas.enabled=true时才会加载这个配置类
@Configuration
@ConditionalOnProperty(name = "spring.saas.enabled", havingValue = "true", matchIfMissing = false)
public class SecureMultiTenantDruidConfig {
    
    @Autowired
    private TenantDataSourceService tenantDataSourceService;
    
    /**
     * 安全的主数据源配置
     * @return 主数据源
     */
    @Bean(name = "saasMasterDataSource")
    @ConfigurationProperties("spring.datasource.druid.master")
    public DataSource saasMasterDataSource() {
        // 临时移除DruidProperties依赖，直接返回数据源
        DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
        return dataSource;
    }
    
    /**
     * 安全的多租户路由数据源
     * 这是主要的数据源Bean，被@Primary标记，确保所有数据访问都经过租户路由
     * 为培训记录管理模块提供租户数据隔离支持
     * 
     * @param saasMasterDataSource 安全的主数据源
     * @return 租户路由数据源
     */
    @Bean(name = "tenantDataSource")
    @Primary
    public DataSource tenantDataSource(@Qualifier("saasMasterDataSource") DataSource saasMasterDataSource) {
        Map<Object, Object> targetDataSources = new HashMap<>();
        
        // 添加主数据源（系统表和培训记录等共享表）
        targetDataSources.put("master", saasMasterDataSource);
        
        // 加载租户数据源（按需创建）
        Map<String, DataSource> tenantDataSources = tenantDataSourceService.loadTenantDataSources();
        targetDataSources.putAll(tenantDataSources);
        
        // 创建安全的租户路由数据源
        SecureTenantRoutingDataSource routingDataSource = new SecureTenantRoutingDataSource();
        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.setDefaultTargetDataSource(saasMasterDataSource);
        
        // 添加连接验证器，确保连接属于正确的租户
        routingDataSource.setConnectionValidators(Collections.singletonList(
            new TenantAwareConnectionValidator()
        ));
        
        // 初始化数据源
        routingDataSource.afterPropertiesSet();
        
        return routingDataSource;
    }
    
    /**
     * 租户感知的连接验证器
     * 作为独立的Bean供其他组件使用
     * 
     * @return 连接验证器
     */
    @Bean
    public TenantAwareConnectionValidator tenantAwareConnectionValidator() {
        return new TenantAwareConnectionValidator();
    }
}