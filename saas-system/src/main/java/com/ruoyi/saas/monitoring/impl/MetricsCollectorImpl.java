package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.MetricsCollector;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import com.ruoyi.saas.monitoring.model.ApiMetrics;
import com.ruoyi.saas.monitoring.model.BusinessMetrics;
import com.ruoyi.saas.monitoring.model.ResourceMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;

/**
 * 指标收集器实现类
 * 实现具体的指标收集逻辑
 * 
 * @author ruoyi
 */
@Service
public class MetricsCollectorImpl implements MetricsCollector {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsCollectorImpl.class);
    
    @Autowired
    private TenantMonitoringService tenantMonitoringService;
    
    @Override
    public ResourceMetrics collectResourceMetrics(String tenantId) {
        logger.debug("收集租户 {} 的资源使用指标", tenantId);
        
        ResourceMetrics metrics = new ResourceMetrics(tenantId);
        
        try {
            // 获取系统资源信息
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            
            // 尝试获取CPU使用率（使用反射避免访问限制）
            try {
                if (osBean.getClass().getName().equals("com.sun.management.OperatingSystemMXBean")) {
                    // 使用反射调用getSystemCpuLoad方法
                    java.lang.reflect.Method method = osBean.getClass().getMethod("getSystemCpuLoad");
                    Double cpuLoad = (Double) method.invoke(osBean);
                    metrics.setCpuUsage(cpuLoad * 100);
                } else {
                    metrics.setCpuUsage(0); // 不支持时设为0
                }
            } catch (Exception e) {
                logger.debug("无法获取CPU使用率: {}", e.getMessage());
                metrics.setCpuUsage(0);
            }
            
            // 获取内存使用情况
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory() / (1024 * 1024); // MB
            long freeMemory = runtime.freeMemory() / (1024 * 1024);
            long usedMemory = totalMemory - freeMemory;
            
            metrics.setMemoryUsed(usedMemory);
            metrics.setMemoryTotal(totalMemory);
            metrics.setMemoryUsage(totalMemory > 0 ? (double) usedMemory / totalMemory * 100 : 0);
            
            // 获取活跃连接数（从监控服务中获取）
            metrics.setActiveConnections((int) tenantMonitoringService.getMetricValue(tenantId, "active_connections"));
            
            // 磁盘使用情况可以从系统中获取或配置文件中读取
            // 这里使用模拟数据，实际应用中应从系统获取
            metrics.setDiskTotal(1024 * 1024); // 假设总磁盘空间为1TB
            metrics.setDiskUsed(1024 * 100); // 假设已使用100GB
            metrics.setDiskUsage(metrics.getDiskTotal() > 0 ? 
                (double) metrics.getDiskUsed() / metrics.getDiskTotal() * 100 : 0);
            
        } catch (Exception e) {
            logger.error("收集资源指标失败: {}", e.getMessage());
        }
        
        return metrics;
    }
    
    @Override
    public ApiMetrics collectApiMetrics(String tenantId) {
        logger.debug("收集租户 {} 的API调用指标", tenantId);
        
        ApiMetrics metrics = new ApiMetrics(tenantId);
        
        try {
            // 从监控服务中获取API调用统计
            metrics.setTotalCalls(tenantMonitoringService.getMetricValue(tenantId, "query_count"));
            metrics.setFailedCalls(tenantMonitoringService.getMetricValue(tenantId, "error_count"));
            metrics.setSlowCalls(tenantMonitoringService.getMetricValue(tenantId, "slow_query_count"));
            metrics.setSuccessCalls(metrics.getTotalCalls() - metrics.getFailedCalls());
            
            // 计算平均响应时间
            long totalExecutionTime = tenantMonitoringService.getMetricValue(tenantId, "query_execution_time");
            if (metrics.getTotalCalls() > 0) {
                metrics.setAvgResponseTime((double) totalExecutionTime / metrics.getTotalCalls());
            }
            
            // 设置最大响应时间（需要在记录时保存）
            metrics.setMaxResponseTime(tenantMonitoringService.getMetricValue(tenantId, "max_response_time"));
            
            // 计算错误率
            metrics.calculateErrorRate();
            
        } catch (Exception e) {
            logger.error("收集API指标失败: {}", e.getMessage());
        }
        
        return metrics;
    }
    
    @Override
    public BusinessMetrics collectBusinessMetrics(String tenantId) {
        logger.debug("收集租户 {} 的业务指标", tenantId);
        
        BusinessMetrics metrics = new BusinessMetrics(tenantId);
        
        try {
            // 从监控服务或其他业务服务中获取业务指标
            // 这里使用模拟数据，实际应用中应从相应的业务服务获取
            metrics.setActiveUsers(tenantMonitoringService.getMetricValue(tenantId, "active_users"));
            metrics.setNewUsers(tenantMonitoringService.getMetricValue(tenantId, "new_users"));
            metrics.setDataRecords(tenantMonitoringService.getMetricValue(tenantId, "data_records"));
            metrics.setTransactionCount(tenantMonitoringService.getMetricValue(tenantId, "transaction_count"));
            
            // 添加自定义业务指标
            metrics.addCustomMetric("login_count", tenantMonitoringService.getMetricValue(tenantId, "login_count"));
            metrics.addCustomMetric("logout_count", tenantMonitoringService.getMetricValue(tenantId, "logout_count"));
            
        } catch (Exception e) {
            logger.error("收集业务指标失败: {}", e.getMessage());
        }
        
        return metrics;
    }
}