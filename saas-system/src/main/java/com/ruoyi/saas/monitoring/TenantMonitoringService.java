package com.ruoyi.saas.monitoring;

import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.saas.config.SaasProperties;
import com.ruoyi.saas.domain.SaasPerformanceStats;
import com.ruoyi.saas.service.ISaasPerformanceStatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 租户监控服务
 * 负责监控租户的运行状态和性能指标
 * 在phase >= 2时启用
 *
 * @author ruoyi
 */
@Component
public class TenantMonitoringService {

    private static final Logger logger = LoggerFactory.getLogger(TenantMonitoringService.class);
    
    // 内存中的性能指标缓存，用于快速查询
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, AtomicLong>> tenantMetricsCache = new ConcurrentHashMap<>();
    
    // 批量操作慢操作缓存
    private final List<SlowOperationInfo> slowBatchOperationsCache = new ArrayList<>();
    
    // 慢查询阈值
    private int slowSqlThreshold;
    
    public TenantMonitoringService() {
        this.slowSqlThreshold = 5000; // 默认5秒
    }
    
    @Autowired
    public void setSaasProperties(SaasProperties saasProperties) {
        if (saasProperties != null) {
            // 从Performance属性中获取慢操作阈值
            if (saasProperties.getPerformance() != null) {
                this.slowSqlThreshold = saasProperties.getPerformance().getSlowOperationThreshold();
            } else if (saasProperties.getMonitoring() != null) {
                // 向后兼容：如果Performance不存在，尝试从Monitoring获取
                this.slowSqlThreshold = saasProperties.getMonitoring().getSlowSqlThreshold();
            }
        }
    }
    
    /**
     * 记录租户性能指标
     * @param tenantId 租户ID
     * @param metric 指标名称
     * @param value 指标值
     */
    public void recordMetric(String tenantId, String metric, long value) {
        logger.debug("记录租户性能指标: {}, 指标: {}, 值: {}", tenantId, metric, value);
        
        // 更新内存缓存
        tenantMetricsCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(metric, k -> new AtomicLong(0))
                .addAndGet(value);
        
        // 对于重要指标，同步到数据库
        if (isImportantMetric(metric)) {
            saveImportantMetricToDatabase(tenantId, metric, value);
        }
    }
    
    /**
     * 检查租户健康状态
     * @param tenantId 租户ID
     * @return 健康状态
     */
    public HealthStatus checkHealth(String tenantId) {
        logger.debug("检查租户健康状态: {}", tenantId);
        HealthStatus healthStatus = new HealthStatus(HealthStatus.Status.UP);
        StringBuilder messageBuilder = new StringBuilder();
        
        try {
            // 1. 检查性能指标
            PerformanceSummary summary = getPerformanceSummary(tenantId);
            
            // 2. 检查慢查询情况
            long slowQueryCount = summary.getSlowQueryCount();
            if (slowQueryCount > 10) {
                healthStatus.setStatus(HealthStatus.Status.WARNING);
                messageBuilder.append("慢查询数量过多(")
                             .append(slowQueryCount)
                             .append(")；");
            } else if (slowQueryCount > 50) {
                healthStatus.setStatus(HealthStatus.Status.DOWN);
                messageBuilder.append("严重慢查询问题(")
                             .append(slowQueryCount)
                             .append(")；");
            }
            
            // 3. 检查平均执行时间
            double avgExecutionTime = summary.getAvgExecutionTime();
            if (avgExecutionTime > 500) {
                healthStatus.setStatus(HealthStatus.Status.WARNING);
                messageBuilder.append("平均查询响应时间过长(")
                             .append(String.format("%.2f", avgExecutionTime))
                             .append("ms)；");
            } else if (avgExecutionTime > 1000) {
                healthStatus.setStatus(HealthStatus.Status.DOWN);
                messageBuilder.append("严重响应延迟(")
                             .append(String.format("%.2f", avgExecutionTime))
                             .append("ms)；");
            }
            
            // 4. 检查批量操作状态
            Map<String, Object> batchSummary = getBatchPerformanceSummary(tenantId);
            if (batchSummary != null) {
                long errorCount = (Long) batchSummary.getOrDefault("batchOperationErrors", 0L);
                long totalOps = (Long) batchSummary.getOrDefault("totalBatchOperations", 0L);
                
                // 检查错误率
                if (totalOps > 0) {
                    double errorRate = (double) errorCount / totalOps * 100;
                    if (errorRate > 5.0) {
                        healthStatus.setStatus(HealthStatus.Status.WARNING);
                        messageBuilder.append("批量操作错误率过高(")
                                     .append(String.format("%.2f", errorRate))
                                     .append("%)；");
                    } else if (errorRate > 10.0) {
                        healthStatus.setStatus(HealthStatus.Status.DOWN);
                        messageBuilder.append("严重批量操作失败(")
                                     .append(String.format("%.2f", errorRate))
                                     .append("%)；");
                    }
                }
            }
            
            // 5. 检查慢批量操作
            List<Map<String, Object>> slowOperations = getSlowBatchOperations(tenantId, 10);
            if (slowOperations.size() > 5) {
                healthStatus.setStatus(HealthStatus.Status.WARNING);
                messageBuilder.append("慢批量操作过多(")
                             .append(slowOperations.size())
                             .append(")；");
            }
            
            // 6. 检查指标缓存是否存在（租户是否活跃）
            if (!tenantMetricsCache.containsKey(tenantId)) {
                healthStatus.setStatus(HealthStatus.Status.WARNING);
                messageBuilder.append("租户最近无活动指标；");
            }
            
            // 设置状态消息
            if (messageBuilder.length() > 0) {
                // 移除最后的分号
                healthStatus.setMessage(messageBuilder.substring(0, messageBuilder.length() - 1));
            } else {
                healthStatus.setMessage("租户运行正常");
            }
            
        } catch (Exception e) {
            logger.error("检查租户健康状态失败: {}", e.getMessage());
            healthStatus.setStatus(HealthStatus.Status.WARNING);
            healthStatus.setMessage("健康检查执行异常: " + e.getMessage());
        }
        
        logger.debug("租户健康状态检查结果 - 租户: {}, 状态: {}, 消息: {}", 
                    tenantId, healthStatus.getStatus(), healthStatus.getMessage());
        return healthStatus;
    }
    
    /**
     * 记录慢SQL
     * @param tenantId 租户ID
     * @param sql SQL语句
     * @param executionTime 执行时间（毫秒）
     */
    public void recordSlowSql(String tenantId, String sql, long executionTime) {
        logger.warn("检测到慢SQL - 租户: {}, 执行时间: {}ms, SQL: {}", tenantId, executionTime, sql);
        
        // 记录慢SQL到性能监控表
        saveSlowSqlToDatabase(tenantId, sql, executionTime);
        
        // 如果超过严重阈值，记录到错误日志
        if (executionTime > slowSqlThreshold * 2) {
            logger.error("严重慢查询警告 - 租户: {}, 执行时间: {}ms, SQL: {}", tenantId, executionTime, sql);
        }
    }
    
    /**
     * 获取租户性能指标
     * @param tenantId 租户ID
     * @param metric 指标名称
     * @return 指标值
     */
    public long getMetricValue(String tenantId, String metric) {
        ConcurrentHashMap<String, AtomicLong> tenantMetrics = tenantMetricsCache.get(tenantId);
        if (tenantMetrics != null) {
            AtomicLong value = tenantMetrics.get(metric);
            if (value != null) {
                return value.get();
            }
        }
        return 0;
    }
    
    /**
     * 记录批量操作
     * @param tenantId 租户ID
     * @param operationName 操作名称
     * @param executionTime 执行时间
     * @param batchSize 批量大小
     * @param success 是否成功
     */
    public void recordBatchOperation(String tenantId, String operationName, long executionTime, int batchSize, boolean success) {
        ConcurrentHashMap<String, AtomicLong> tenantMetrics = tenantMetricsCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>());
        
        // 记录操作数量
        if (success) {
            tenantMetrics.computeIfAbsent("batch_operation_success", k -> new AtomicLong()).incrementAndGet();
        } else {
            tenantMetrics.computeIfAbsent("batch_operation_error", k -> new AtomicLong()).incrementAndGet();
        }
        
        // 记录执行时间和操作大小
        tenantMetrics.computeIfAbsent("batch_operation_time", k -> new AtomicLong()).addAndGet(executionTime);
        tenantMetrics.computeIfAbsent("batch_operation_size", k -> new AtomicLong()).addAndGet(batchSize);
        
        // 如果操作执行时间过长，记录为慢操作
        if (executionTime > slowSqlThreshold) {
            recordSlowBatchOperation(tenantId, operationName, executionTime, batchSize);
        }
    }
    
    /**
     * 记录慢批量操作
     * @param tenantId 租户ID
     * @param operationName 操作名称
     * @param executionTime 执行时间
     * @param batchSize 批量大小
     */
    public void recordSlowBatchOperation(String tenantId, String operationName, long executionTime, int batchSize) {
        synchronized (slowBatchOperationsCache) {
            // 添加新的慢操作记录
            slowBatchOperationsCache.add(new SlowOperationInfo(tenantId, operationName, executionTime, batchSize));
            
            // 保持缓存大小在合理范围内，删除最旧的记录
            if (slowBatchOperationsCache.size() > 1000) {
                slowBatchOperationsCache.remove(0);
            }
        }
    }
    
    /**
     * 检查是否为重要指标
     */
    private boolean isImportantMetric(String metric) {
        return metric.contains("execution_time") || metric.contains("error") || metric.contains("slow") 
            || metric.contains("batch_operation");
    }
    
    /**
     * 保存重要指标到数据库
     */
    private void saveImportantMetricToDatabase(String tenantId, String metric, long value) {
        try {
            // 异步保存到数据库
            SpringUtils.getBean(org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor.class)
                    .execute(() -> {
                        try {
                            // 这里可以实现将重要指标保存到专门的指标表
                            logger.debug("异步保存重要指标: {}, {}, {}", tenantId, metric, value);
                        } catch (Exception e) {
                            logger.debug("保存指标到数据库失败: {}", e.getMessage());
                        }
                    });
        } catch (Exception e) {
            logger.debug("获取线程池失败: {}", e.getMessage());
        }
    }
    
    /**
     * 保存慢SQL到数据库
     */
    private void saveSlowSqlToDatabase(String tenantId, String sql, long executionTime) {
        try {
            ISaasPerformanceStatsService statsService = SpringUtils.getBean(ISaasPerformanceStatsService.class);
            SaasPerformanceStats stats = new SaasPerformanceStats();
            stats.setTenantId(tenantId);
            stats.setQueryType("SLOW_SQL");
            stats.setExecutionTime((int) executionTime);
            stats.setRecordCount(0); // 慢SQL记录不需要记录行数
            stats.setExecutedAt(new Date());
            
            // 设置备注信息，存储SQL语句
            stats.setRemark(sql);
            
            statsService.insertSaasPerformanceStats(stats);
        } catch (Exception e) {
            logger.debug("保存慢SQL到数据库失败: {}", e.getMessage());
        }
    }
    
    /**
     * 清理租户指标缓存
     * @param tenantId 租户ID
     */
    public void clearMetricCache(String tenantId) {
        tenantMetricsCache.remove(tenantId);
        logger.debug("清理租户 {} 的指标缓存", tenantId);
    }
    
    /**
     * 获取租户查询性能摘要
     * @param tenantId 租户ID
     * @return 性能摘要信息
     */
    public PerformanceSummary getPerformanceSummary(String tenantId) {
        PerformanceSummary summary = new PerformanceSummary();
        summary.setTenantId(tenantId);
        
        // 从缓存中获取指标
        ConcurrentHashMap<String, AtomicLong> tenantMetrics = tenantMetricsCache.get(tenantId);
        if (tenantMetrics != null) {
            summary.setTotalQueries(tenantMetrics.getOrDefault("query_count", new AtomicLong(0)).get());
            summary.setTotalExecutionTime(tenantMetrics.getOrDefault("query_execution_time", new AtomicLong(0)).get());
            summary.setSlowQueryCount(tenantMetrics.getOrDefault("slow_query_count", new AtomicLong(0)).get());
        }
        
        return summary;
    }
    
    /**
     * 获取租户批量操作性能摘要
     * @param tenantId 租户ID
     * @return 批量操作性能摘要数据
     */
    public Map<String, Object> getBatchPerformanceSummary(String tenantId) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("tenantId", tenantId);
        
        // 从缓存中获取批量操作相关指标
        ConcurrentHashMap<String, AtomicLong> tenantMetrics = tenantMetricsCache.get(tenantId);
        if (tenantMetrics != null) {
            summary.put("totalBatchOperations", tenantMetrics.getOrDefault("batch_operation_success", new AtomicLong(0)).get());
            summary.put("totalBatchExecutionTime", tenantMetrics.getOrDefault("batch_operation_time", new AtomicLong(0)).get());
            summary.put("totalBatchSize", tenantMetrics.getOrDefault("batch_operation_size", new AtomicLong(0)).get());
            summary.put("batchOperationErrors", tenantMetrics.getOrDefault("batch_operation_error", new AtomicLong(0)).get());
            
            // 计算平均执行时间
            long totalOps = ((Number)summary.getOrDefault("totalBatchOperations", 0L)).longValue();
            if (totalOps > 0) {
                long totalTime = ((Number)summary.getOrDefault("totalBatchExecutionTime", 0L)).longValue();
                summary.put("avgExecutionTime", (double) totalTime / totalOps);
            }
        }
        
        return summary;
    }
    
    /**
     * 获取所有租户批量操作性能统计
     * @param limit 返回数量限制
     * @return 租户批量操作性能统计列表
     */
    public List<Map<String, Object>> getAllTenantBatchPerformanceStats(int limit) {
        List<Map<String, Object>> statsList = new ArrayList<>();
        
        // 收集所有租户的批量操作性能统计
        int count = 0;
        for (Map.Entry<String, ConcurrentHashMap<String, AtomicLong>> entry : tenantMetricsCache.entrySet()) {
            if (count >= limit) {
                break;
            }
            
            String tenantId = entry.getKey();
            ConcurrentHashMap<String, AtomicLong> metrics = entry.getValue();
            
            // 只添加有批量操作记录的租户
            if (metrics.containsKey("batch_operation_success")) {
                Map<String, Object> stat = new HashMap<>();
                stat.put("tenantId", tenantId);
                stat.put("batchOperationCount", metrics.get("batch_operation_success").get());
                stat.put("totalExecutionTime", metrics.getOrDefault("batch_operation_time", new AtomicLong(0)).get());
                stat.put("errorCount", metrics.getOrDefault("batch_operation_error", new AtomicLong(0)).get());
                
                statsList.add(stat);
                count++;
            }
        }
        
        // 按批量操作数量降序排序
        statsList.sort((a, b) -> Long.compare(
            (Long) b.getOrDefault("batchOperationCount", 0L),
            (Long) a.getOrDefault("batchOperationCount", 0L)
        ));
        
        return statsList;
    }
    
    /**
     * 获取批量操作慢查询列表
     * @param tenantId 租户ID（可选）
     * @param limit 返回数量限制
     * @return 慢批量操作列表
     */
    public List<Map<String, Object>> getSlowBatchOperations(String tenantId, int limit) {
        List<Map<String, Object>> slowOperations = new ArrayList<>();
        
        // 从慢操作缓存中获取数据
        synchronized (slowBatchOperationsCache) {
            for (SlowOperationInfo info : slowBatchOperationsCache) {
                // 如果指定了租户ID，则只返回该租户的慢操作
                if (tenantId != null && !tenantId.equals(info.getTenantId())) {
                    continue;
                }
                
                Map<String, Object> operation = new HashMap<>();
                operation.put("tenantId", info.getTenantId());
                operation.put("operationName", info.getOperationName());
                operation.put("executionTime", info.getExecutionTime());
                operation.put("operationSize", info.getOperationSize());
                operation.put("timestamp", info.getTimestamp());
                
                slowOperations.add(operation);
                
                if (slowOperations.size() >= limit) {
                    break;
                }
            }
        }
        
        // 按执行时间降序排序
        slowOperations.sort((a, b) -> Long.compare(
            (Long) b.getOrDefault("executionTime", 0L),
            (Long) a.getOrDefault("executionTime", 0L)
        ));
        
        return slowOperations;
    }
    
    /**
     * 获取批量操作并发统计
     * @return 并发统计数据
     */
    public Map<String, Object> getBatchConcurrencyStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计当前活跃的批量操作租户数
        int activeTenants = 0;
        long totalActiveOperations = 0;
        
        for (Map.Entry<String, ConcurrentHashMap<String, AtomicLong>> entry : tenantMetricsCache.entrySet()) {
            ConcurrentHashMap<String, AtomicLong> metrics = entry.getValue();
            if (metrics.containsKey("batch_operation_start") && !metrics.containsKey("batch_operation_end")) {
                activeTenants++;
                totalActiveOperations++;
            }
        }
        
        stats.put("activeTenants", activeTenants);
        stats.put("totalActiveOperations", totalActiveOperations);
        
        return stats;
    }
    
    /**
     * 慢操作信息内部类
     */
    private static class SlowOperationInfo {
        private String tenantId;
        private String operationName;
        private long executionTime;
        private int operationSize;
        private long timestamp;
        
        public SlowOperationInfo(String tenantId, String operationName, long executionTime, int operationSize) {
            this.tenantId = tenantId;
            this.operationName = operationName;
            this.executionTime = executionTime;
            this.operationSize = operationSize;
            this.timestamp = System.currentTimeMillis();
        }
        
        public String getTenantId() {
            return tenantId;
        }
        
        public String getOperationName() {
            return operationName;
        }
        
        public long getExecutionTime() {
            return executionTime;
        }
        
        public int getOperationSize() {
            return operationSize;
        }
        
        public long getTimestamp() {
            return timestamp;
        }
    }
    
    /**
     * 性能摘要内部类
     */
    public static class PerformanceSummary {
        private String tenantId;
        private long totalQueries;
        private long totalExecutionTime;
        private long slowQueryCount;
        
        // getters and setters
        public String getTenantId() {
            return tenantId;
        }
        
        public void setTenantId(String tenantId) {
            this.tenantId = tenantId;
        }
        
        public long getTotalQueries() {
            return totalQueries;
        }
        
        public void setTotalQueries(long totalQueries) {
            this.totalQueries = totalQueries;
        }
        
        public long getTotalExecutionTime() {
            return totalExecutionTime;
        }
        
        public void setTotalExecutionTime(long totalExecutionTime) {
            this.totalExecutionTime = totalExecutionTime;
        }
        
        public long getSlowQueryCount() {
            return slowQueryCount;
        }
        
        public void setSlowQueryCount(long slowQueryCount) {
            this.slowQueryCount = slowQueryCount;
        }
        
        public double getAvgExecutionTime() {
            return totalQueries > 0 ? (double) totalExecutionTime / totalQueries : 0;
        }
    }
    
    /**
     * 健康状态内部类
     */
    public static class HealthStatus {
        private Status status;
        private String message;
        
        public enum Status {
            UP, DOWN, WARNING
        }
        
        public HealthStatus(Status status) {
            this.status = status;
        }
        
        // getters and setters
        public Status getStatus() {
            return status;
        }
        
        public void setStatus(Status status) {
            this.status = status;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}