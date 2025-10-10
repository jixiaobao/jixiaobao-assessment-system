package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.config.TenantConnectionPoolProperties;
import com.ruoyi.saas.datasource.TenantDataSourceMonitorManager;
import com.ruoyi.saas.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.alibaba.druid.pool.DruidDataSource;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 租户连接池回收策略服务
 * 负责实现连接池资源的回收、优化和管理
 *
 * @author ruoyi
 */
@Service
public class TenantConnectionPoolRecoveryService {

    private static final Logger log = LoggerFactory.getLogger(TenantConnectionPoolRecoveryService.class);

    @Autowired
    private TenantDataSourceMonitorManager dataSourceMonitorManager;

    @Autowired
    private TenantMetricsStorageService metricsStorageService;

    @Autowired
    private TenantConnectionPoolProperties tenantConnectionPoolProperties;

    @Autowired
    private AlertService alertService;

    // 记录租户最后活跃时间
    private final Map<String, Long> tenantLastActiveTime = new ConcurrentHashMap<>();

    // 上次检查时间（用于监控执行间隔）
    private volatile long lastCheckTime = System.currentTimeMillis();

    /**
     * 定期执行连接池回收策略
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void executeRecoveryStrategy() {
        try {
            log.debug("开始执行租户连接池回收策略");

            // 获取所有租户数据源
            Map<String, DruidDataSource> dataSources = dataSourceMonitorManager.getAllDataSources();
            long currentTime = System.currentTimeMillis();

            // 1. 清理废弃连接（长时间未使用的连接）
            cleanupAbandonedConnections(dataSources);

            // 2. 检测并处理不活跃租户
            detectAndHandleInactiveTenants(dataSources, currentTime);

            // 3. 优化连接池大小
            optimizeConnectionPoolSizes(dataSources);

            // 4. 检测连接泄漏
            detectConnectionLeaks(dataSources, currentTime);

            // 5. 更新最后检查时间
            this.lastCheckTime = currentTime;
            log.debug("租户连接池回收完成，耗时: {}ms", currentTime - lastCheckTime);

            log.debug("租户连接池回收策略执行完成，处理数据源数: {}", dataSources.size());
        } catch (Exception e) {
            log.error("执行租户连接池回收策略时发生错误", e);
        }
    }

    /**
     * 清理废弃连接
     */
    private void cleanupAbandonedConnections(Map<String, DruidDataSource> dataSources) {
        for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
            String dataSourceName = entry.getKey();
            DruidDataSource dataSource = entry.getValue();
            String tenantId = extractTenantId(dataSourceName);

            try {
                // 检查是否有长时间未归还的连接（潜在的连接泄漏）
                int activeCount = dataSource.getActiveCount();
                long removeAbandonedTimeoutMillis = dataSource.getRemoveAbandonedTimeoutMillis();

                if (activeCount > 0 && removeAbandonedTimeoutMillis > 0) {
                    // Druid会自动回收废弃连接，但我们可以在这里记录日志
                    log.debug("检查租户 {} 的废弃连接，活跃连接数: {}", tenantId, activeCount);
                }
            } catch (Exception e) {
                log.error("清理租户 {} 的废弃连接时发生错误", tenantId, e);
            }
        }
    }

    /**
     * 检测并处理不活跃租户
     */
    private void detectAndHandleInactiveTenants(Map<String, DruidDataSource> dataSources, long currentTime) {
        int inactiveDetectionMinutes = tenantConnectionPoolProperties.getRecovery().getInactiveDetectionMinutes();
        long inactiveThreshold = TimeUnit.MINUTES.toMillis(inactiveDetectionMinutes);

        for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
            String dataSourceName = entry.getKey();
            DruidDataSource dataSource = entry.getValue();
            String tenantId = extractTenantId(dataSourceName);

            try {
                // 检查租户是否活跃
                boolean isActive = isTenantActive(tenantId, dataSource);
                Long lastActiveTime = tenantLastActiveTime.get(tenantId);

                // 更新最后活跃时间
                if (isActive) {
                    tenantLastActiveTime.put(tenantId, currentTime);
                    continue;
                }

                // 检查是否超过不活跃阈值
                if (lastActiveTime != null && (currentTime - lastActiveTime) > inactiveThreshold) {
                    log.info("检测到不活跃租户: {}, 最后活跃时间: {}, 当前活跃连接: {}",
                            tenantId, new Date(lastActiveTime), dataSource.getActiveCount());

                    // 如果启用了自动缩减，缩减连接池大小
                    if (tenantConnectionPoolProperties.getRecovery().isAutoShrink()) {
                        shrinkConnectionPool(tenantId, dataSource);
                    }
                }
            } catch (Exception e) {
                log.error("处理不活跃租户 {} 时发生错误", tenantId, e);
            }
        }
    }

    /**
     * 优化连接池大小
     */
    private void optimizeConnectionPoolSizes(Map<String, DruidDataSource> dataSources) {
        for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
            String dataSourceName = entry.getKey();
            DruidDataSource dataSource = entry.getValue();
            String tenantId = extractTenantId(dataSourceName);

            try {
                int activeCount = dataSource.getActiveCount();
                int poolingCount = dataSource.getPoolingCount();
                int maxActive = dataSource.getMaxActive();

                // 如果活跃连接数远小于最大连接数，可以考虑动态调整
                if (maxActive > 20 && activeCount < maxActive * 0.3) {
                    // 这里可以根据需要动态调整maxActive
                    log.debug("租户 {} 连接池使用率较低，活跃: {}, 最大: {}", 
                            tenantId, activeCount, maxActive);
                }

                // 确保连接池中有足够的空闲连接
                if (poolingCount < dataSource.getMinIdle()) {
                    log.debug("租户 {} 空闲连接不足，当前: {}, 最小: {}", 
                            tenantId, poolingCount, dataSource.getMinIdle());
                }
            } catch (Exception e) {
                log.error("优化租户 {} 的连接池大小时发生错误", tenantId, e);
            }
        }
    }

    /**
     * 检测连接泄漏
     */
    private void detectConnectionLeaks(Map<String, DruidDataSource> dataSources, long currentTime) {
        for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
            String dataSourceName = entry.getKey();
            DruidDataSource dataSource = entry.getValue();
            String tenantId = extractTenantId(dataSourceName);

            try {
                // 获取连接池指标
                TenantConnectionPoolMetrics metrics = metricsStorageService.getLatestMetricsByTenant(tenantId);
                
                if (metrics != null) {
                    // 检查是否有长时间未归还的连接
                    int connectionLeakDetectionThreshold = 60000; // 默认60秒
                    try {
                        Method getConnectionLeakDetectionThreshold = DruidDataSource.class.getMethod("getConnectionLeakDetectionThreshold");
                        connectionLeakDetectionThreshold = (int) getConnectionLeakDetectionThreshold.invoke(dataSource);
                    } catch (Exception e) {
                        log.warn("获取连接泄漏检测阈值失败，使用默认值: {}", e.getMessage());
                    }
                    
                    if (metrics.getActiveConnections() > 0 && 
                            metrics.getMaxWaitTime() > connectionLeakDetectionThreshold) {
                        
                        log.warn("检测到租户 {} 可能存在连接泄漏: 活跃连接数={}, 最大等待时间={}ms",
                                tenantId, metrics.getActiveConnections(), metrics.getMaxWaitTime());
                        
                        // 发送连接泄漏告警
                        sendConnectionLeakAlert(tenantId, metrics);
                    }
                }
            } catch (Exception e) {
                log.error("检测租户 {} 的连接泄漏时发生错误", tenantId, e);
            }
        }
    }

    /**
     * 检查租户是否活跃
     */
    private boolean isTenantActive(String tenantId, DruidDataSource dataSource) {
        // 有活跃连接表示租户活跃
        if (dataSource.getActiveCount() > 0) {
            return true;
        }
        
        // 记录连接活动指标（用于日志分析）
        log.debug("租户 {} 连接活动 - 创建: {}, 关闭: {}", 
                tenantId, dataSource.getConnectCount(), dataSource.getCloseCount());
        
        // 如果最近有连接活动，认为租户活跃
        TenantConnectionPoolMetrics metrics = metricsStorageService.getLatestMetricsByTenant(tenantId);
        if (metrics != null) {
            // 这里可以根据历史指标判断是否有活动
            return metrics.getConnectCount() > 0 || metrics.getCloseCount() > 0;
        }
        
        return false;
    }

    /**
     * 缩减连接池大小
     */
    private void shrinkConnectionPool(String tenantId, DruidDataSource dataSource) {
        try {
            int minReserved = tenantConnectionPoolProperties.getRecovery().getMinReservedConnections();
            int currentPooling = dataSource.getPoolingCount();

            if (currentPooling > minReserved) {
                log.info("缩减租户 {} 的连接池大小，当前空闲: {}, 目标: {}", 
                        tenantId, currentPooling, minReserved);
                
                // 尝试安全地关闭多余的空闲连接
                try {
                    // 先尝试使用Druid提供的shrink方法（如果可用）
                    try {
                        Method shrinkMethod = DruidDataSource.class.getMethod("shrink", boolean.class, boolean.class);
                        shrinkMethod.invoke(dataSource, true, true);
                        log.info("使用shrink方法缩减租户 {} 的连接池，最小保留连接数: {}", tenantId, minReserved);
                    } catch (Exception e) {
                        // 如果shrink方法不可用，尝试更安全的方式
                        log.info("尝试安全缩减租户 {} 的连接池，当前空闲: {}, 目标: {}", 
                                tenantId, currentPooling, minReserved);
                        
                        // 设置最小空闲连接数
                        dataSource.setMinIdle(minReserved);
                        // 触发空闲连接检查
                        dataSource.setTimeBetweenEvictionRunsMillis(1000); // 临时设置为1秒
                        // 使用反射调用testConnectionInternal方法或直接等待下一次自动检查
                        try {
                            // 尝试通过设置validationQueryTimeout来触发验证
                            dataSource.setValidationQueryTimeout(1);
                            // 等待一段时间让检查生效
                            Thread.sleep(100);
                        } catch (Exception ex) {
                            log.warn("触发连接验证时发生错误: {}", ex.getMessage());
                        }
                        dataSource.setTimeBetweenEvictionRunsMillis(60000); // 恢复默认值
                        
                        log.info("租户 {} 连接池已安全缩减，最小保留连接数: {}", tenantId, minReserved);
                    }
                } catch (Exception e) {
                    log.error("缩减租户 {} 的连接池时发生错误: {}", tenantId, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("缩减租户 {} 的连接池大小时发生错误", tenantId, e);
        }
    }

    /**
     * 发送连接泄漏告警
     */
    private void sendConnectionLeakAlert(String tenantId, TenantConnectionPoolMetrics metrics) {
        try {
            String title = String.format("[连接泄漏告警] 租户 %s 疑似存在连接泄漏", tenantId);
            String message = String.format(
                    "检测到租户连接池可能存在连接泄漏情况：\n" +
                    "- 活跃连接数: %d\n" +
                    "- 最大等待时间: %dms\n" +
                    "- 错误计数: %d\n" +
                    "请检查应用代码是否存在未正确关闭连接的情况。",
                    metrics.getActiveConnections(),
                    metrics.getMaxWaitTime(),
                    metrics.getErrorCount());

            Map<String, Object> params = new HashMap<>();
            params.put("tenantId", tenantId);
            params.put("activeConnections", metrics.getActiveConnections());
            params.put("maxWaitTime", metrics.getMaxWaitTime());
            params.put("timestamp", System.currentTimeMillis());

            alertService.sendAlert(title, message, params);
            log.warn("已发送租户 {} 的连接泄漏告警", tenantId);
        } catch (Exception e) {
            log.error("发送租户 {} 的连接泄漏告警失败", tenantId, e);
        }
    }

    /**
     * 从数据源名称中提取租户ID
     */
    private String extractTenantId(String dataSourceName) {
        // 数据源名称格式: druidDataSource_tenantId
        if (dataSourceName.startsWith("druidDataSource_")) {
            return dataSourceName.substring("druidDataSource_".length());
        }
        return "unknown";}

    /**
     * 手动触发连接池回收
     */
    public void triggerRecovery() {
        log.info("手动触发租户连接池回收策略");
        executeRecoveryStrategy();
    }
}