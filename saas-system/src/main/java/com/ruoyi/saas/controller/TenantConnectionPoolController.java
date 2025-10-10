package com.ruoyi.saas.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.datasource.TenantDataSourceMonitorManager;
import com.ruoyi.saas.monitoring.TenantConnectionPoolMetrics;
import com.ruoyi.saas.monitoring.TenantMetricsStorageService;
import com.ruoyi.saas.monitoring.TenantMetricsSummary;
import com.ruoyi.saas.monitoring.TenantConnectionPoolMetricsCollector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.alibaba.druid.pool.DruidDataSource;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 租户连接池监控控制器
 * 提供API用于查询和展示租户连接池指标数据
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/connection-pool")
public class TenantConnectionPoolController {

    private static final Logger log = LoggerFactory.getLogger(TenantConnectionPoolController.class);

    @Autowired
    private TenantMetricsStorageService metricsStorageService;
    
    @Autowired
    private TenantConnectionPoolMetricsCollector metricsCollector;

    @Autowired
    private TenantDataSourceMonitorManager dataSourceMonitorManager;
    
    /**
     * 获取所有租户的最新连接池指标
     * 
     * @return 所有租户的最新指标数据
     */
    /**
     * 获取所有租户最新指标
     * @return 最新指标列表
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:metrics')")
    @GetMapping("/metrics/latest")
    public AjaxResult getAllLatestMetrics() {
        Map<String, TenantConnectionPoolMetrics> metricsMap = metricsStorageService.getAllLatestMetrics();
        return AjaxResult.success(metricsMap);
    }
    
    /**
     * 获取指定租户的最新连接池指标
     * 
     * @param tenantId 租户ID
     * @return 租户的最新指标数据
     */
    /**
     * 获取指定租户最新指标
     * @param tenantId 租户ID
     * @return 最新指标
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:metrics')")
    @GetMapping("/metrics/latest/{tenantId}")
    public AjaxResult getLatestMetricsByTenant(@PathVariable String tenantId) {
        TenantConnectionPoolMetrics metrics = metricsStorageService.getLatestMetricsByTenant(tenantId);
        if (metrics != null) {
            return AjaxResult.success(metrics);
        } else {
            return AjaxResult.error("未找到租户的连接池指标数据");
        }
    }
    
    /**
     * 获取指定租户的连接池指标历史数据
     * 
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 历史指标数据列表
     */
    /**
     * 获取租户历史指标
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 历史指标数据
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:history')")
    @GetMapping("/metrics/history/{tenantId}")
    public AjaxResult getMetricsHistory(
            @PathVariable String tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        
        List<TenantConnectionPoolMetrics> history = metricsStorageService.getMetricsHistoryByTenant(
                tenantId, startTime.getTime(), endTime.getTime());
        
        return AjaxResult.success(history);
    }
    
    /**
     * 获取指定租户的连接池指标统计摘要
     * 
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计摘要数据
     */
    /**
     * 获取指标摘要统计
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计摘要
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:summary')")
    @GetMapping("/metrics/summary/{tenantId}")
    public AjaxResult getMetricsSummary(
            @PathVariable String tenantId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date endTime) {
        
        TenantMetricsSummary summary = metricsStorageService.getMetricsSummary(
                tenantId, startTime.getTime(), endTime.getTime());
        
        if (summary != null) {
            return AjaxResult.success(summary);
        } else {
            return AjaxResult.error("未找到指定时间范围内的指标数据");
        }
    }
    
    /**
     * 检查租户连接池是否存在异常
     * 
     * @param tenantId 租户ID
     * @return 异常信息列表
     */
    /**
     * 检查异常情况
     * @param tenantId 租户ID
     * @return 异常检测结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:detect')")
    @GetMapping("/check/anomalies/{tenantId}")
    public AjaxResult checkAnomalies(@PathVariable String tenantId) {
        List<String> anomalies = metricsStorageService.checkForAnomalies(tenantId);
        return AjaxResult.success(anomalies);
    }
    
    /**
     * 手动触发连接池指标收集
     * 
     * @return 操作结果
     */
    /**
     * 获取所有租户连接池状态
     * @return 租户连接池状态列表
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:list')")
    @GetMapping("/list")
    public TableDataInfo getConnectionPoolStatus() {
        try {
            // 获取所有租户数据源
            Map<String, DruidDataSource> dataSources = dataSourceMonitorManager.getAllDataSources();
            
            List<Map<String, Object>> resultList = new ArrayList<>();
            
            for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
                String dataSourceName = entry.getKey();
                DruidDataSource dataSource = entry.getValue();
                String tenantId = extractTenantId(dataSourceName);
                
                Map<String, Object> poolInfo = new HashMap<>();
                poolInfo.put("tenantId", tenantId);
                poolInfo.put("activeConnections", dataSource.getActiveCount());
                poolInfo.put("idleConnections", dataSource.getPoolingCount());
                poolInfo.put("waitThreadCount", dataSource.getWaitThreadCount());
                poolInfo.put("maxActive", dataSource.getMaxActive());
                poolInfo.put("minIdle", dataSource.getMinIdle());
                poolInfo.put("initialSize", dataSource.getInitialSize());
                poolInfo.put("errorCount", dataSource.getErrorCount());
                poolInfo.put("connectCount", dataSource.getConnectCount());
                poolInfo.put("closeCount", dataSource.getCloseCount());
                poolInfo.put("removeAbandoned", dataSource.isRemoveAbandoned());
                poolInfo.put("removeAbandonedTimeoutMillis", dataSource.getRemoveAbandonedTimeoutMillis());
                
                // 使用反射获取连接泄漏检测阈值
                try {
                    Method getConnectionLeakDetectionThreshold = DruidDataSource.class.getMethod("getConnectionLeakDetectionThreshold");
                    Integer leakThreshold = (Integer) getConnectionLeakDetectionThreshold.invoke(dataSource);
                    poolInfo.put("connectionLeakDetectionThreshold", leakThreshold);
                } catch (Exception e) {
                    log.warn("获取租户 {} 连接泄漏检测阈值失败", tenantId);
                    poolInfo.put("connectionLeakDetectionThreshold", "N/A");
                }
                
                // 计算使用率
                double usageRate = dataSource.getMaxActive() > 0 ? 
                        (dataSource.getActiveCount() * 100.0) / dataSource.getMaxActive() : 0;
                poolInfo.put("usageRate", String.format("%.1f", usageRate));
                
                resultList.add(poolInfo);
            }
            
            // 按使用率排序（降序）
            resultList.sort((o1, o2) -> Double.compare(
                    Double.parseDouble((String)o2.get("usageRate")),
                    Double.parseDouble((String)o1.get("usageRate"))
            ));
            
            TableDataInfo result = new TableDataInfo();
                result.setRows(resultList);
                result.setTotal(resultList.size());
                return result;
            } catch (Exception e) {
                TableDataInfo result = new TableDataInfo();
                result.setRows(new ArrayList<>());
                result.setTotal(0);
                result.setMsg(e.getMessage());
                return result;
        }
    }

    /**
     * 手动触发连接池指标收集
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:collect')")
    @PostMapping("/metrics/collect")
    public AjaxResult triggerMetricsCollection() {
        try {
            metricsCollector.triggerMetricsCollection();
            return AjaxResult.success("连接池指标收集已触发");
        } catch (Exception e) {
            return AjaxResult.error("触发指标收集失败: " + e.getMessage());
        }
    }

    /**
     * 手动触发连接池状态检查
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:check')")
    @PostMapping("/check")
    public AjaxResult triggerPoolStatusCheck() {
        try {
            metricsCollector.triggerPoolStatusCheck();
            return AjaxResult.success("已触发连接池状态检查");
        } catch (Exception e) {
            return AjaxResult.error("触发连接池状态检查失败: " + e.getMessage());
        }
    }

    /**
     * 手动触发连接池回收
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:recover')")
    @PostMapping("/recover")
    public AjaxResult triggerPoolRecovery() {
        try {
            metricsCollector.triggerPoolRecovery();
            return AjaxResult.success("已触发连接池回收");
        } catch (Exception e) {
            return AjaxResult.error("触发连接池回收失败: " + e.getMessage());
        }
    }

    /**
     * 获取连接池告警阈值配置
     * @return 告警阈值配置
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:config')")
    @GetMapping("/thresholds")
    public AjaxResult getAlertThresholds() {
        try {
            // 这里可以从配置中获取阈值信息
            Map<String, Object> thresholds = new HashMap<>();
            thresholds.put("activeConnectionPercentage", 80); // 默认值
            thresholds.put("waitingThreads", 10); // 默认值
            thresholds.put("errorCount", 5); // 默认值
            thresholds.put("connectionLeakDetectionThreshold", 30000); // 默认值，单位毫秒
            
            return AjaxResult.success("获取成功", thresholds);
        } catch (Exception e) {
            return AjaxResult.error("获取告警阈值失败: " + e.getMessage());
        }
    }

    /**
     * 重置指定租户的连接池
     * @param tenantId 租户ID
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:reset')")
    @PostMapping("/reset/{tenantId}")
    public AjaxResult resetConnectionPool(@PathVariable String tenantId) {
        try {
            DruidDataSource dataSource = dataSourceMonitorManager.getTenantDataSource(tenantId);
            if (dataSource == null) {
                return AjaxResult.error("未找到租户的数据源");
            }
            
            // 重置连接池（通过关闭并重启连接池实现）
            log.info("开始重置租户 {} 的连接池", tenantId);
            // 关闭连接池
            dataSource.close();
            // 重新初始化连接池
            dataSource.init();
            log.info("租户 {} 的连接池已重置", tenantId);
            
            return AjaxResult.success("连接池重置成功");
        } catch (Exception e) {
            return AjaxResult.error("重置连接池失败: " + e.getMessage());
        }
    }

    /**
     * 获取连接池统计信息
     * @return 统计信息
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:statistics')")
    @GetMapping("/statistics")
    public AjaxResult getPoolStatistics() {
        try {
            Map<String, DruidDataSource> dataSources = dataSourceMonitorManager.getAllDataSources();
            
            int totalTenants = dataSources.size();
            int highUsageCount = 0; // 使用率超过80%
            int errorCount = 0; // 有错误的连接池数
            int waitThreadCount = 0; // 总等待线程数
            int totalActiveConnections = 0;
            int totalIdleConnections = 0;
            
            for (Map.Entry<String, DruidDataSource> entry : dataSources.entrySet()) {
                DruidDataSource dataSource = entry.getValue();
                
                totalActiveConnections += dataSource.getActiveCount();
                totalIdleConnections += dataSource.getPoolingCount();
                waitThreadCount += dataSource.getWaitThreadCount();
                
                // 计算使用率
                double usageRate = dataSource.getMaxActive() > 0 ? 
                        (dataSource.getActiveCount() * 100.0) / dataSource.getMaxActive() : 0;
                
                if (usageRate > 80) {
                    highUsageCount++;
                }
                
                if (dataSource.getErrorCount() > 0) {
                    errorCount++;
                }
            }
            
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalTenants", totalTenants);
            statistics.put("highUsageCount", highUsageCount);
            statistics.put("errorCount", errorCount);
            statistics.put("waitThreadCount", waitThreadCount);
            statistics.put("totalActiveConnections", totalActiveConnections);
            statistics.put("totalIdleConnections", totalIdleConnections);
            
            return AjaxResult.success("获取成功", statistics);
        } catch (Exception e) {
            return AjaxResult.error("获取统计信息失败: " + e.getMessage());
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
        return "unknown";
    }
    
    /**
     * 清理过期的指标数据
     * 
     * @param beforeTime 清理此时间之前的数据
     * @return 清理的数据条数
     */
    /**
     * 清理过期指标数据
     * @param beforeTime 清理此时间之前的数据
     * @return 清理结果
     */
    @PreAuthorize("@ss.hasPermi('saas:connection-pool:cleanup')")
    @DeleteMapping("/metrics/cleanup")
    public AjaxResult cleanupOldMetrics(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") Date beforeTime) {
        
        int cleanedCount = metricsStorageService.cleanupExpiredMetrics(beforeTime.getTime());
        return AjaxResult.success("已清理 " + cleanedCount + " 条过期的指标数据");
    }
}