package com.ruoyi.saas.monitoring;

import com.alibaba.druid.pool.DruidDataSource;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.config.TenantConnectionPoolProperties;
import com.ruoyi.saas.datasource.TenantDataSourceMonitorManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 租户连接池指标收集器
 * 负责定期收集和存储所有租户的连接池指标数据
 * 
 * @author ruoyi
 */
@Component
public class TenantConnectionPoolMetricsCollector implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(TenantConnectionPoolMetricsCollector.class);
    
    @Autowired
    private SaasProperties saasProperties;
    
    @Autowired
    private TenantDataSourceMonitorManager dataSourceMonitorManager;
    
    @Autowired
    private TenantMetricsStorageService metricsStorageService;
    
    @Autowired
    private TenantConnectionPoolAlertService connectionPoolAlertService;

    @Autowired
    private TenantConnectionPoolRecoveryService connectionPoolRecoveryService;

    @Autowired
    private TenantConnectionPoolProperties tenantConnectionPoolProperties;
    // 上次收集的活跃连接数，用于计算变化量
    private final Map<String, AtomicLong> lastActiveConnections = new ConcurrentHashMap<>();
    
    // 上次收集的等待线程数，用于计算变化量
    private final Map<String, AtomicLong> lastWaitThreadCount = new ConcurrentHashMap<>();
    
    /**
     * 应用启动时初始化收集器
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 检查是否启用监控（根据phase阶段或直接启用）
        if (saasProperties.getPhase() >= 3 || saasProperties.isEnabled()) {
            log.info("初始化租户连接池指标收集器");
            // 首次收集，初始化基准数据
            collectAndStoreMetrics();
        }
    }
    
    /**
     * 定期收集并存储连接池指标
     * 使用配置文件中的收集间隔时间
     */
    @Scheduled(fixedRateString = "${spring.saas.monitoring.collection-interval-seconds:60}000")
    public void collectAndStoreMetrics() {
        // 检查是否启用监控（根据phase阶段或直接启用）
        if (!(saasProperties.getPhase() >= 3 || saasProperties.isEnabled())) {
            return;
        }
        
        try {
            log.debug("开始收集租户连接池指标");
            
            // 获取所有注册的租户数据源
            Map<String, DruidDataSource> dataSources = dataSourceMonitorManager.getAllDataSources();
            
            for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
                String dataSourceName = entry.getKey();
                DruidDataSource dataSource = entry.getValue();
                
                // 提取租户ID
                String tenantId = extractTenantId(dataSourceName);
                
                // 收集指标
                TenantConnectionPoolMetrics metrics = collectMetricsForTenant(tenantId, dataSource);
                
                // 计算变化量
                calculateMetricsChanges(tenantId, metrics);
                
                // 存储指标
                metricsStorageService.storeMetrics(metrics);
                
                log.debug("租户 {} 连接池指标: 活跃连接={}, 空闲连接={}, 等待线程={}", 
                        tenantId, metrics.getActiveConnections(), metrics.getIdleConnections(), metrics.getWaitThreadCount());
                
                // 使用独立的告警服务检查告警阈值
                if (connectionPoolAlertService != null) {
                    connectionPoolAlertService.checkConnectionPoolStatus(tenantId, metrics);
                }
            }
            
            log.debug("租户连接池指标收集完成，共收集 {} 个租户的数据", dataSources.size());
            
            // 收集完成后，检查是否需要执行回收策略
            if (tenantConnectionPoolProperties != null && 
                tenantConnectionPoolProperties.getRecovery() != null && 
                tenantConnectionPoolProperties.getRecovery().isEnabled()) {
                log.debug("连接池回收策略已启用");
            }
            
        } catch (Exception e) {
            log.error("收集租户连接池指标时发生错误", e);
        }
    }
    
    /**
     * 为单个租户收集连接池指标
     */
    private TenantConnectionPoolMetrics collectMetricsForTenant(String tenantId, DruidDataSource dataSource) {
        TenantConnectionPoolMetrics metrics = new TenantConnectionPoolMetrics();
        metrics.setTenantId(tenantId);
        metrics.setCollectTime(System.currentTimeMillis());
        
        // 基础连接池指标
        metrics.setActiveConnections(dataSource.getActiveCount());
        metrics.setIdleConnections(dataSource.getPoolingCount()); // Druid中idleCount等价于poolingCount
        metrics.setPoolingCount(dataSource.getPoolingCount());
        metrics.setWaitThreadCount(dataSource.getWaitThreadCount());
        metrics.setConnectCount(dataSource.getConnectCount());
        metrics.setCloseCount(dataSource.getCloseCount());
        
        // 性能指标
        // Druid数据源不直接提供平均活动时间，使用合理的默认值
        metrics.setAvgActiveTime(0);
        metrics.setAvgConnectTime(0);
        metrics.setMaxActiveTime(0);
        metrics.setMaxWaitTime(dataSource.getMaxWait()); // 获取最大等待时间
        
        // 错误和异常计数
        metrics.setErrorCount(dataSource.getErrorCount());
        metrics.setRollbackCount(dataSource.getRollbackCount());
        
        // 收集连接池配置信息
        metrics.setRemoveAbandoned(dataSource.isRemoveAbandoned());
        metrics.setRemoveAbandonedTimeoutMillis(dataSource.getRemoveAbandonedTimeoutMillis());
        // 兼容处理连接泄漏检测阈值
        try {
            // 反射获取connectionLeakDetectionThreshold属性
            java.lang.reflect.Field field = DruidDataSource.class.getDeclaredField("connectionLeakDetectionThreshold");
            field.setAccessible(true);
            metrics.setConnectionLeakDetectionThreshold(field.getLong(dataSource));
        } catch (Exception e) {
            // 如果获取失败，使用默认值
            metrics.setConnectionLeakDetectionThreshold(0);
            log.warn("无法获取连接泄漏检测阈值", e);
        }
        metrics.setMaxActive(dataSource.getMaxActive());
        metrics.setMinIdle(dataSource.getMinIdle());
        
        return metrics;
    }
    
    /**
     * 计算指标变化量
     */
    private void calculateMetricsChanges(String tenantId, TenantConnectionPoolMetrics metrics) {
        // 计算活跃连接变化量
        AtomicLong lastActive = lastActiveConnections.computeIfAbsent(tenantId, k -> new AtomicLong(0));
        long currentActive = metrics.getActiveConnections();
        metrics.setActiveConnectionChange(currentActive - lastActive.getAndSet(currentActive));
        
        // 计算等待线程变化量
        AtomicLong lastWait = lastWaitThreadCount.computeIfAbsent(tenantId, k -> new AtomicLong(0));
        long currentWait = metrics.getWaitThreadCount();
        metrics.setWaitThreadChange(currentWait - lastWait.getAndSet(currentWait));
    }
    
    /**
     * 从数据源名称中提取租户ID
     */
    private String extractTenantId(String dataSourceName) {
        // 数据源名称格式: druidDataSource_tenantId
        if (dataSourceName.startsWith("druidDataSource_")) {
            return dataSourceName.substring("druidDataSource_".length());
        }
        return "unknown";
    }
    
    /**
     * 手动触发指标收集（用于API调用）
     */
    public void triggerMetricsCollection() {
        collectAndStoreMetrics();
    }
    
    /**
     * 手动触发连接池状态检查
     */
    public void triggerPoolStatusCheck() {
        log.info("手动触发连接池状态检查");
        Map<String, DruidDataSource> dataSources = dataSourceMonitorManager.getAllDataSources();
        for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
            String dataSourceName = entry.getKey();
            DruidDataSource dataSource = entry.getValue();
            String tenantId = extractTenantId(dataSourceName);
            
            try {
                TenantConnectionPoolMetrics metrics = new TenantConnectionPoolMetrics();
                metrics.setTenantId(tenantId);
                metrics.setActiveConnections(dataSource.getActiveCount());
                metrics.setIdleConnections(dataSource.getPoolingCount());
                metrics.setWaitThreadCount(dataSource.getWaitThreadCount());
                metrics.setErrorCount(dataSource.getErrorCount());
                metrics.setMaxWaitTime(dataSource.getMaxWait());
                metrics.setRemoveAbandoned(dataSource.isRemoveAbandoned());
                // 兼容处理连接泄漏检测阈值
                try {
                    // 反射获取connectionLeakDetectionThreshold属性
                    java.lang.reflect.Field field = DruidDataSource.class.getDeclaredField("connectionLeakDetectionThreshold");
                    field.setAccessible(true);
                    metrics.setConnectionLeakDetectionThreshold(field.getLong(dataSource));
                } catch (Exception e) {
                    // 如果获取失败，使用默认值
                    metrics.setConnectionLeakDetectionThreshold(0);
                    log.warn("无法获取连接泄漏检测阈值", e);
                }
                
                if (connectionPoolAlertService != null) {
                    connectionPoolAlertService.checkConnectionPoolStatus(tenantId, metrics);
                }
            } catch (Exception e) {
                log.error("检查租户 {} 的连接池状态时发生错误", tenantId, e);
            }
        }
    }
    
    /**
     * 手动触发连接池回收
     */
    public void triggerPoolRecovery() {
        log.info("手动触发连接池回收");
        if (connectionPoolRecoveryService != null) {
            connectionPoolRecoveryService.triggerRecovery();
        }
    }
}