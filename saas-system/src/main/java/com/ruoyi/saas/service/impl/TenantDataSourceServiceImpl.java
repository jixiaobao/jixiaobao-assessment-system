package com.ruoyi.saas.service.impl;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.ruoyi.saas.config.TenantConnectionPoolProperties;
import com.ruoyi.saas.datasource.TenantDataSourceMonitorManager;
import com.ruoyi.saas.service.TenantDataSourceService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.sql.DataSource;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 租户数据源服务实现类
 * 
 * @author ruoyi
 */
@Service
public class TenantDataSourceServiceImpl implements TenantDataSourceService {
    
    private final TenantDataSourceMonitorManager dataSourceMonitorManager;
    private final TenantConnectionPoolProperties tenantConnectionPoolProperties;
    
    // 缓存租户数据源
    private final Map<String, DataSource> tenantDataSourceCache = new ConcurrentHashMap<>();
    
    // 基础数据库配置，从环境变量或配置文件读取
    private final String dbUrlTemplate;
    private final String dbUsername;
    private final String dbPassword;
    private final String dbDriver;
    
    // 环境变量对象
    private final Environment environment;
    
    // 日志记录器
    private static final Logger log = LoggerFactory.getLogger(TenantDataSourceServiceImpl.class);
    
    public TenantDataSourceServiceImpl(Environment environment, TenantDataSourceMonitorManager dataSourceMonitorManager, TenantConnectionPoolProperties tenantConnectionPoolProperties) {
        this.tenantConnectionPoolProperties = tenantConnectionPoolProperties;
        // 初始化environment字段
        this.environment = environment;
        // 初始化其他依赖
        this.dataSourceMonitorManager = dataSourceMonitorManager;
        
        // 从配置文件读取数据库模板配置，如果没有配置则使用默认值
        // 与application-saas.yml中的配置前缀保持一致
        this.dbUrlTemplate = environment.getProperty("spring.saas.datasource.url-template", "jdbc:mysql://localhost:3306/ry-vue_%s?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8");
        this.dbUsername = environment.getProperty("spring.saas.datasource.username", "");
        this.dbPassword = environment.getProperty("spring.saas.datasource.password", "");
        this.dbDriver = environment.getProperty("spring.saas.datasource.driver", "com.mysql.cj.jdbc.Driver");
        
        // 验证必要的配置项是否存在
        if (!StringUtils.hasText(dbUsername) || !StringUtils.hasText(dbPassword)) {
            log.warn("租户数据源用户名或密码未配置，请确保在配置文件中正确设置");
        }
    }
    
    @Override
    public Map<String, DataSource> loadTenantDataSources() {
        // 目前返回缓存中的数据源
        // 在生产环境中，应该从配置中心或数据库动态加载租户信息
        // 并确保缓存中的数据源与实际配置保持同步
        return new HashMap<>(tenantDataSourceCache);
    }
    
    @Override
    public DataSource createTenantDataSource(String tenantId) {
        log.info("开始创建租户数据源，租户ID: {}", tenantId);
        
        // 检查缓存中是否已存在
        if (tenantDataSourceCache.containsKey(tenantId)) {
            log.debug("租户数据源已存在于缓存中，租户ID: {}", tenantId);
            return tenantDataSourceCache.get(tenantId);
        }
        
        try {
            // 创建新的数据源
            DruidDataSource dataSource = DruidDataSourceBuilder.create().build();
            
            // 配置数据源参数
            String jdbcUrl = getTenantJdbcUrl(tenantId);
            String username = getTenantUsername(tenantId);
            
            dataSource.setUrl(jdbcUrl);
            dataSource.setUsername(username);
            dataSource.setPassword(getTenantPassword(tenantId));
            dataSource.setDriverClassName(dbDriver);
            
            // 根据租户类型应用对应的连接池配置
            String tenantType = getTenantType(tenantId);
            TenantConnectionPoolProperties.PoolConfig poolConfig = tenantConnectionPoolProperties.getPoolConfigByType(tenantType);
            
            log.debug("应用租户类型 [{}] 的连接池配置，租户ID: {}", tenantType, tenantId);
            
            // 应用连接池参数
            dataSource.setInitialSize(poolConfig.getInitialSize());
            dataSource.setMinIdle(poolConfig.getMinIdle());
            dataSource.setMaxActive(poolConfig.getMaxActive());
            dataSource.setMaxWait(poolConfig.getMaxWait());
            
            // 应用连接池回收策略
            dataSource.setRemoveAbandoned(true);
            dataSource.setRemoveAbandonedTimeoutMillis(300000);
            dataSource.setLogAbandoned(true);
            // 设置连接泄漏检测阈值 (60秒)
            int connectionLeakDetectionThreshold = 60000;
            try {
                Method setConnectionLeakDetectionThreshold = DruidDataSource.class.getMethod("setConnectionLeakDetectionThreshold", int.class);
                setConnectionLeakDetectionThreshold.invoke(dataSource, connectionLeakDetectionThreshold);
                log.debug("租户 {} 连接泄漏检测阈值已设置为 {} 毫秒", tenantId, connectionLeakDetectionThreshold);
            } catch (Exception e) {
                log.warn("设置租户 {} 连接泄漏检测阈值失败: {}", tenantId, e.getMessage());
            }
            
            // 配置连接验证
            dataSource.setValidationQuery("SELECT 1 FROM DUAL");
            dataSource.setTestWhileIdle(true);
            dataSource.setTestOnBorrow(false);
            dataSource.setTestOnReturn(false);
            
            // 配置监控过滤器
            dataSource.setFilters("stat,wall,log4j2");
            
            // 启用全局统计
            dataSource.setUseGlobalDataSourceStat(true);
            
            // 异步初始化
            dataSource.setAsyncInit(true);
            
            // 如果启用了资源隔离，计算并限制最大连接数
            if (tenantConnectionPoolProperties.getResourceIsolation().isEnabled()) {
                int maxPercent = tenantConnectionPoolProperties.getResourceIsolation().getMaxConnectionPercent();
                // 这里可以根据系统总连接数限制单个租户的最大连接数
                // 目前先使用配置的最大连接数
                log.debug("启用租户资源隔离，最大连接数占比: {}%", maxPercent);
            }
            
            // 初始化数据源
            dataSource.init();
            
            // 缓存数据源
            tenantDataSourceCache.put(tenantId, dataSource);
            
            // 注册到监控系统
            dataSourceMonitorManager.registerTenantDataSource(tenantId, dataSource);
            
            log.info("租户数据源创建成功，租户ID: {}, 数据库URL: {}, 配置: {}", 
                    tenantId, jdbcUrl, poolConfig.toString());
            return dataSource;
        } catch (Exception e) {
            log.error("创建租户数据源失败，租户ID: {}", tenantId, e);
            throw new RuntimeException("创建租户数据源失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void refreshTenantDataSource(String tenantId) {
        log.info("开始刷新租户数据源，租户ID: {}", tenantId);
        try {
            // 移除旧数据源
            removeTenantDataSource(tenantId);
            // 创建新数据源
            createTenantDataSource(tenantId);
            log.info("租户数据源刷新成功，租户ID: {}", tenantId);
        } catch (Exception e) {
            log.error("刷新租户数据源失败，租户ID: {}", tenantId, e);
            throw new RuntimeException("刷新租户数据源失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void removeTenantDataSource(String tenantId) {
        log.info("开始移除租户数据源，租户ID: {}", tenantId);
        try {
            DataSource dataSource = tenantDataSourceCache.remove(tenantId);
            if (dataSource != null) {
                if (dataSource instanceof DruidDataSource) {
                    log.debug("关闭租户数据源连接池，租户ID: {}", tenantId);
                    ((DruidDataSource) dataSource).close();
                }
                // 从监控系统中注销
                dataSourceMonitorManager.unregisterTenantDataSource(tenantId);
                log.info("租户数据源移除成功，租户ID: {}", tenantId);
            } else {
                log.debug("租户数据源不存在，无需移除，租户ID: {}", tenantId);
            }
        } catch (Exception e) {
            log.error("移除租户数据源失败，租户ID: {}", tenantId, e);
            // 继续执行，不抛出异常
        }
    }
    
    /**
     * 获取租户特定的JDBC URL
     * 使用配置文件中的模板并替换租户ID
     */
    private String getTenantJdbcUrl(String tenantId) {
        return String.format(dbUrlTemplate, tenantId);
    }
    
    /**
     * 获取租户特定的用户名
     * 在生产环境中，可以从租户配置中读取特定用户名
     */
    private String getTenantUsername(String tenantId) {
        // 支持从配置中获取特定租户的用户名，格式为: spring.saas.datasource.tenant.{tenantId}.username
        String tenantSpecificUsername = environment.getProperty("spring.saas.datasource.tenant." + tenantId + ".username");
        return StringUtils.hasText(tenantSpecificUsername) ? tenantSpecificUsername : dbUsername;
    }
    
    /**
     * 获取租户特定的密码
     * 在生产环境中，应该从安全的配置源中获取并进行解密处理
     */
    private String getTenantPassword(String tenantId) {
        // 支持从配置中获取特定租户的密码，格式为: spring.saas.datasource.tenant.{tenantId}.password
        String tenantSpecificPassword = environment.getProperty("spring.saas.datasource.tenant." + tenantId + ".password");
        return StringUtils.hasText(tenantSpecificPassword) ? tenantSpecificPassword : dbPassword;
    }
    
    /**
     * 获取租户类型
     * 在实际应用中，这里应该根据租户等级或其他策略确定租户类型
     * @param tenantId 租户ID
     * @return 租户类型
     */
    private String getTenantType(String tenantId) {
        // 示例：根据租户ID的某些规则判断租户类型
        // 实际应用中应该从租户服务或数据库中获取租户等级
        if (tenantId.contains("large") || tenantId.startsWith("vip")) {
            return "large";
        } else if (tenantId.contains("small") || tenantId.startsWith("test")) {
            return "small";
        }
        return "default";
    }
}