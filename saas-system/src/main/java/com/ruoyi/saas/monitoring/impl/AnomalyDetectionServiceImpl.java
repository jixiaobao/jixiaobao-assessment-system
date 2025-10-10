package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.AnomalyDetectionService;
import com.ruoyi.saas.monitoring.model.AnomalyEvent;
import com.ruoyi.saas.monitoring.model.ApiMetrics;
import com.ruoyi.saas.monitoring.model.BusinessMetrics;
import com.ruoyi.saas.monitoring.model.ResourceMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 异常检测服务实现类
 * 基于历史数据和静态阈值的异常检测
 * 
 * @author ruoyi
 */
@Service
public class AnomalyDetectionServiceImpl implements AnomalyDetectionService {
    
    private static final Logger logger = LoggerFactory.getLogger(AnomalyDetectionServiceImpl.class);
    
    // 历史指标缓存（用于快速访问）
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, List<Double>>> historicalMetricsCache = 
        new ConcurrentHashMap<>();
    
    // 检测结果缓存（用于连续触发检测）
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, Integer>> detectionResultCache = 
        new ConcurrentHashMap<>();
    
    // 静态阈值配置
    private final Map<String, Double> staticThresholds = new HashMap<String, Double>() {
        {
            put("cpu_usage", 85.0);        // CPU使用率超过85%报警
            put("memory_usage", 90.0);     // 内存使用率超过90%报警
            put("disk_usage", 95.0);       // 磁盘使用率超过95%报警
            put("api_error_rate", 5.0);    // API错误率超过5%报警
            put("avg_response_time", 2000.0); // 平均响应时间超过2秒报警
            put("active_connections", 100.0); // 活跃连接数超过100报警
        }
    };
    
    // 连续触发次数配置
    private final Map<String, Integer> consecutiveTimesConfig = new HashMap<String, Integer>() {
        {
            put("cpu_usage", 3);          // CPU使用率异常需要连续3次触发
            put("memory_usage", 3);       // 内存使用率异常需要连续3次触发
            put("disk_usage", 2);         // 磁盘使用率异常需要连续2次触发
            put("api_error_rate", 2);     // API错误率异常需要连续2次触发
            put("avg_response_time", 3);   // 响应时间异常需要连续3次触发
        }
    };
    
    @Override
    public boolean isAnomaly(String tenantId, String metricName, double currentValue) {
        logger.debug("检测租户 {} 的指标 {} 是否异常，当前值: {}", tenantId, metricName, currentValue);
        
        // 1. 首先检查静态阈值
        Double staticThreshold = staticThresholds.get(metricName);
        if (staticThreshold != null && currentValue > staticThreshold) {
            // 需要连续触发多次才算异常
            int consecutiveTimes = consecutiveTimesConfig.getOrDefault(metricName, 1);
            return checkConsecutiveAnomaly(tenantId, metricName, consecutiveTimes);
        }
        
        // 2. 如果有足够的历史数据，使用基于统计的方法
        List<Double> historicalValues = getHistoricalValues(tenantId, metricName, 7, ChronoUnit.DAYS);
        if (historicalValues.size() >= 10) {
            // 计算均值和标准差
            double mean = calculateMean(historicalValues);
            double stdDev = calculateStandardDeviation(historicalValues, mean);
            
            // 使用3σ原则检测异常
            double lowerBound = mean - 3 * stdDev;
            double upperBound = mean + 3 * stdDev;
            
            boolean isAnomaly = currentValue < lowerBound || currentValue > upperBound;
            
            if (isAnomaly) {
                logger.debug("基于统计检测到异常: 指标={}, 当前值={}, 均值={}, 标准差={}, 范围=[{}, {}]",
                    metricName, currentValue, mean, stdDev, lowerBound, upperBound);
            }
            
            return isAnomaly;
        }
        
        // 3. 数据不足，只使用静态阈值
        return staticThreshold != null && currentValue > staticThreshold;
    }
    
    @Override
    public List<AnomalyEvent> detectResourceAnomalies(String tenantId, ResourceMetrics resourceMetrics) {
        List<AnomalyEvent> anomalies = new ArrayList<>();
        
        // 检测CPU使用率异常
        if (isAnomaly(tenantId, "cpu_usage", resourceMetrics.getCpuUsage())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "CPU_OVERUSE", 
                String.format("CPU使用率异常: %.2f%%", resourceMetrics.getCpuUsage()),
                AnomalyEvent.AnomalySeverity.WARNING
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("cpu_usage"));
            anomalies.add(anomaly);
        }
        
        // 检测内存使用率异常
        if (isAnomaly(tenantId, "memory_usage", resourceMetrics.getMemoryUsage())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "MEMORY_OVERUSE", 
                String.format("内存使用率异常: %.2f%%", resourceMetrics.getMemoryUsage()),
                AnomalyEvent.AnomalySeverity.WARNING
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("memory_usage"));
            anomalies.add(anomaly);
        }
        
        // 检测磁盘使用率异常
        if (isAnomaly(tenantId, "disk_usage", resourceMetrics.getDiskUsage())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "DISK_OVERUSE", 
                String.format("磁盘使用率异常: %.2f%%", resourceMetrics.getDiskUsage()),
                AnomalyEvent.AnomalySeverity.ERROR
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("disk_usage"));
            anomalies.add(anomaly);
        }
        
        // 检测活跃连接数异常
        if (isAnomaly(tenantId, "active_connections", resourceMetrics.getActiveConnections())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "CONNECTION_OVERLOAD", 
                String.format("活跃连接数异常: %d", resourceMetrics.getActiveConnections()),
                AnomalyEvent.AnomalySeverity.WARNING
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("active_connections"));
            anomalies.add(anomaly);
        }
        
        return anomalies;
    }
    
    @Override
    public List<AnomalyEvent> detectApiAnomalies(String tenantId, ApiMetrics apiMetrics) {
        List<AnomalyEvent> anomalies = new ArrayList<>();
        
        // 检测API错误率异常
        if (isAnomaly(tenantId, "api_error_rate", apiMetrics.getErrorRate())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "API_ERROR_RATE_HIGH", 
                String.format("API错误率异常: %.2f%%", apiMetrics.getErrorRate()),
                AnomalyEvent.AnomalySeverity.CRITICAL
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("api_error_rate"));
            anomaly.addAdditionalInfo("failedCalls", apiMetrics.getFailedCalls());
            anomalies.add(anomaly);
        }
        
        // 检测响应时间异常
        if (isAnomaly(tenantId, "avg_response_time", apiMetrics.getAvgResponseTime())) {
            AnomalyEvent anomaly = new AnomalyEvent(
                tenantId, "RESPONSE_TIME_HIGH", 
                String.format("平均响应时间异常: %.2fms", apiMetrics.getAvgResponseTime()),
                AnomalyEvent.AnomalySeverity.WARNING
            );
            anomaly.addAdditionalInfo("threshold", staticThresholds.get("avg_response_time"));
            anomaly.addAdditionalInfo("maxResponseTime", apiMetrics.getMaxResponseTime());
            anomalies.add(anomaly);
        }
        
        return anomalies;
    }
    
    @Override
    public List<AnomalyEvent> detectBusinessAnomalies(String tenantId, BusinessMetrics businessMetrics) {
        List<AnomalyEvent> anomalies = new ArrayList<>();
        
        // 这里可以添加业务相关的异常检测逻辑
        // 例如：检测用户活跃度异常下降、交易量异常波动等
        
        return anomalies;
    }
    
    @Override
    public double calculateMean(List<Double> values) {
        if (values == null || values.isEmpty()) {
            return 0;
        }
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }
    
    @Override
    public double calculateStandardDeviation(List<Double> values, double mean) {
        if (values == null || values.size() <= 1) {
            return 0;
        }
        double variance = values.stream()
            .mapToDouble(x -> Math.pow(x - mean, 2))
            .average()
            .orElse(0);
        return Math.sqrt(variance);
    }
    
    /**
     * 获取历史指标数据
     */
    private List<Double> getHistoricalValues(String tenantId, String metricName, int amount, ChronoUnit unit) {
        // 从缓存中获取历史数据
        ConcurrentHashMap<String, List<Double>> tenantMetrics = 
            historicalMetricsCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>());
        
        return tenantMetrics.computeIfAbsent(metricName, k -> new ArrayList<>());
    }
    
    /**
     * 检查是否连续多次触发异常
     */
    private boolean checkConsecutiveAnomaly(String tenantId, String metricName, int requiredTimes) {
        ConcurrentHashMap<String, Integer> tenantDetections = 
            detectionResultCache.computeIfAbsent(tenantId, k -> new ConcurrentHashMap<>());
        
        // 增加连续触发次数
        int currentCount = tenantDetections.compute(metricName, (k, v) -> (v == null) ? 1 : v + 1);
        
        logger.debug("指标 {} 连续触发次数: {}/{}，租户: {}", 
            metricName, currentCount, requiredTimes, tenantId);
        
        // 如果达到要求的次数，重置计数并返回true
        if (currentCount >= requiredTimes) {
            tenantDetections.put(metricName, 0);
            return true;
        }
        
        return false;
    }
    
    /**
     * 清理过期的检测结果（可以通过定时任务调用）
     */
    public void clearExpiredDetections() {
        // 这里可以实现清理逻辑，例如定期重置所有计数器
        detectionResultCache.clear();
    }
}