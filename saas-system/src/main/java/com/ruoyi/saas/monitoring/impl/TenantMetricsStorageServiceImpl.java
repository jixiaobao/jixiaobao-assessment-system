package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.TenantConnectionPoolMetrics;
import com.ruoyi.saas.monitoring.TenantMetricsStorageService;
import com.ruoyi.saas.monitoring.TenantMetricsSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.stream.Collectors;

/**
 * 租户指标存储服务实现类
 * 使用内存存储租户连接池指标数据
 * 注：在生产环境中，建议扩展此类使用数据库或时序数据库存储指标
 * 
 * @author ruoyi
 */
@Service
public class TenantMetricsStorageServiceImpl implements TenantMetricsStorageService {

    private static final Logger log = LoggerFactory.getLogger(TenantMetricsStorageServiceImpl.class);
    
    // 最大历史数据点数量（每个租户）
    private static final int MAX_HISTORY_POINTS = 1000;
    
    // 最新指标数据缓存（租户ID -> 最新指标）
    private final Map<String, TenantConnectionPoolMetrics> latestMetricsCache = new ConcurrentHashMap<>();
    
    // 历史指标数据存储（租户ID -> 历史指标队列）
    private final Map<String, LinkedBlockingDeque<TenantConnectionPoolMetrics>> historyMetricsMap = new ConcurrentHashMap<>();
    
    @Override
    public void storeMetrics(TenantConnectionPoolMetrics metrics) {
        if (metrics == null || metrics.getTenantId() == null) {
            log.warn("尝试存储无效的指标数据");
            return;
        }
        
        String tenantId = metrics.getTenantId();
        
        // 更新最新指标缓存
        latestMetricsCache.put(tenantId, metrics);
        
        // 存储到历史数据中
        LinkedBlockingDeque<TenantConnectionPoolMetrics> history = historyMetricsMap.computeIfAbsent(tenantId, 
                k -> new LinkedBlockingDeque<>(MAX_HISTORY_POINTS));
        
        synchronized (history) {
            if (history.size() >= MAX_HISTORY_POINTS) {
                history.pollFirst(); // 移除最旧的数据点
            }
            history.offerLast(metrics);
        }
        
        log.debug("已存储租户 {} 的连接池指标数据", tenantId);
    }
    
    @Override
    public void storeMetricsBatch(List<TenantConnectionPoolMetrics> metricsList) {
        if (metricsList == null || metricsList.isEmpty()) {
            return;
        }
        
        for (TenantConnectionPoolMetrics metrics : metricsList) {
            storeMetrics(metrics);
        }
    }
    
    @Override
    public TenantConnectionPoolMetrics getLatestMetricsByTenant(String tenantId) {
        return latestMetricsCache.get(tenantId);
    }
    
    @Override
    public Map<String, TenantConnectionPoolMetrics> getAllLatestMetrics() {
        return new HashMap<>(latestMetricsCache);
    }
    
    @Override
    public List<TenantConnectionPoolMetrics> getMetricsHistoryByTenant(String tenantId, long startTime, long endTime) {
        LinkedBlockingDeque<TenantConnectionPoolMetrics> history = historyMetricsMap.get(tenantId);
        if (history == null || history.isEmpty()) {
            return Collections.emptyList();
        }
        
        synchronized (history) {
            return history.stream()
                    .filter(m -> m.getCollectTime() >= startTime && m.getCollectTime() <= endTime)
                    .collect(Collectors.toList());
        }
    }
    
    @Override
    public TenantMetricsSummary getMetricsSummary(String tenantId, long startTime, long endTime) {
        List<TenantConnectionPoolMetrics> metricsList = getMetricsHistoryByTenant(tenantId, startTime, endTime);
        
        if (metricsList.isEmpty()) {
            return null;
        }
        
        TenantMetricsSummary summary = new TenantMetricsSummary();
        summary.setTenantId(tenantId);
        summary.setStartTime(new Date(startTime));
        summary.setEndTime(new Date(endTime));
        
        // 计算统计数据
        int maxActive = Integer.MIN_VALUE;
        int minActive = Integer.MAX_VALUE;
        long totalActive = 0;
        
        int maxWait = Integer.MIN_VALUE;
        int totalWaitEvents = 0;
        
        long totalCreations = 0;
        long totalCloses = 0;
        
        long maxActiveTime = Long.MIN_VALUE;
        long totalActiveTime = 0;
        long maxWaitTime = Long.MIN_VALUE;
        
        long totalErrors = 0;
        long totalRollbacks = 0;
        
        double peakUsage = 0;
        double totalUsage = 0;
        
        for (TenantConnectionPoolMetrics metrics : metricsList) {
            // 活跃连接统计
            int active = metrics.getActiveConnections();
            maxActive = Math.max(maxActive, active);
            minActive = Math.min(minActive, active);
            totalActive += active;
            
            // 等待线程统计
            int waitThreads = metrics.getWaitThreadCount();
            maxWait = Math.max(maxWait, waitThreads);
            if (waitThreads > 0) {
                totalWaitEvents++;
            }
            
            // 连接使用统计
            totalCreations += metrics.getConnectCount();
            totalCloses += metrics.getCloseCount();
            
            // 性能统计
            maxActiveTime = Math.max(maxActiveTime, metrics.getMaxActiveTime());
            totalActiveTime += metrics.getAvgActiveTime();
            maxWaitTime = Math.max(maxWaitTime, metrics.getMaxWaitTime());
            
            // 错误统计
            totalErrors += metrics.getErrorCount();
            totalRollbacks += metrics.getRollbackCount();
            
            // 使用率统计
            double usage = metrics.getUsageRatio();
            peakUsage = Math.max(peakUsage, usage);
            totalUsage += usage;
        }
        
        // 设置统计结果
        int count = metricsList.size();
        summary.setMaxActiveConnections(maxActive);
        summary.setMinActiveConnections(minActive);
        summary.setAvgActiveConnections((double) totalActive / count);
        
        summary.setMaxWaitThreadCount(maxWait);
        summary.setTotalWaitEvents(totalWaitEvents);
        
        summary.setTotalConnectionCreations(totalCreations);
        summary.setTotalConnectionCloses(totalCloses);
        
        summary.setMaxActiveTime(maxActiveTime);
        summary.setAvgActiveTime((double) totalActiveTime / count);
        summary.setMaxWaitTime(maxWaitTime);
        
        summary.setErrorCount(totalErrors);
        summary.setRollbackCount(totalRollbacks);
        
        summary.setPeakUsageRatio(peakUsage);
        summary.setAvgUsageRatio(totalUsage / count);
        
        return summary;
    }

    @Override
    public int cleanupExpiredMetrics(long beforeTime) {
        int cleanedCount = 0;
        
        // 遍历所有租户的历史指标数据
        for (Map.Entry<String, LinkedBlockingDeque<TenantConnectionPoolMetrics>> entry : historyMetricsMap.entrySet()) {
            LinkedBlockingDeque<TenantConnectionPoolMetrics> history = entry.getValue();
            
            synchronized (history) {
                // 移除指定时间之前的数据
                Iterator<TenantConnectionPoolMetrics> iterator = history.iterator();
                while (iterator.hasNext()) {
                    TenantConnectionPoolMetrics metrics = iterator.next();
                    if (metrics.getCollectTime() < beforeTime) {
                        iterator.remove();
                        cleanedCount++;
                    } else {
                        // 因为队列是按时间排序的，所以可以提前退出
                        break;
                    }
                }
            }
        }
        
        log.debug("清理了 {} 条过期指标数据", cleanedCount);
        return cleanedCount;
    }

    // cleanupExpiredMetrics方法已在上边实现，此处删除重复定义
    
    @Override
    public List<String> checkForAnomalies(String tenantId) {
        List<String> anomalies = new ArrayList<>();
        TenantConnectionPoolMetrics latest = getLatestMetricsByTenant(tenantId);
        
        if (latest == null) {
            anomalies.add("未找到租户的连接池指标数据");
            return anomalies;
        }
        
        // 检查活跃连接数
        if (latest.getActiveConnections() > 0 && latest.getPoolingCount() > 0) {
            double usage = (double) latest.getActiveConnections() / latest.getPoolingCount();
            if (usage > 0.9) {
                anomalies.add(String.format("连接池使用率过高: %.2f%%", usage * 100));
            }
        }
        
        // 检查等待线程
        if (latest.getWaitThreadCount() > 0) {
            anomalies.add(String.format("存在 %d 个等待连接的线程", latest.getWaitThreadCount()));
        }
        
        // 检查错误计数
        if (latest.getErrorCount() > 0) {
            anomalies.add(String.format("检测到 %d 个连接错误", latest.getErrorCount()));
        }
        
        // 检查最大等待时间
        if (latest.getMaxWaitTime() > 5000) { // 超过5秒
            anomalies.add(String.format("连接获取等待时间过长: %dms", latest.getMaxWaitTime()));
        }
        
        return anomalies;
    }
    
    @Override
    public List<?> getHistoricalBusinessMetrics(String tenantId, String metricType, long startTime, long endTime, int limit) {
        LinkedBlockingDeque<TenantConnectionPoolMetrics> history = historyMetricsMap.get(tenantId);
        if (history == null || history.isEmpty()) {
            return Collections.emptyList();
        }
        
        synchronized (history) {
            return history.stream()
                    .filter(m -> m.getCollectTime() >= startTime && m.getCollectTime() <= endTime)
                    .sorted(Comparator.comparingLong(TenantConnectionPoolMetrics::getCollectTime).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());
        }
    }
    
    /**
     * 获取存储的历史数据点数量
     */
    public int getHistorySize(String tenantId) {
        LinkedBlockingDeque<TenantConnectionPoolMetrics> history = historyMetricsMap.get(tenantId);
        return history != null ? history.size() : 0;
    }
}