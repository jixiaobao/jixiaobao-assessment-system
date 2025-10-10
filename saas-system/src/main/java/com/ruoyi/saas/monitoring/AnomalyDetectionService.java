package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.monitoring.model.AnomalyEvent;
import com.ruoyi.saas.monitoring.model.ApiMetrics;
import com.ruoyi.saas.monitoring.model.BusinessMetrics;
import com.ruoyi.saas.monitoring.model.ResourceMetrics;

import java.util.List;

/**
 * 异常检测服务接口
 * 负责检测租户指标的异常情况
 * 
 * @author ruoyi
 */
public interface AnomalyDetectionService {
    
    /**
     * 检测单个指标是否异常
     * 
     * @param tenantId 租户ID
     * @param metricName 指标名称
     * @param currentValue 当前值
     * @return 是否异常
     */
    boolean isAnomaly(String tenantId, String metricName, double currentValue);
    
    /**
     * 检测资源指标异常
     * 
     * @param tenantId 租户ID
     * @param resourceMetrics 资源指标
     * @return 异常事件列表
     */
    List<AnomalyEvent> detectResourceAnomalies(String tenantId, ResourceMetrics resourceMetrics);
    
    /**
     * 检测API指标异常
     * 
     * @param tenantId 租户ID
     * @param apiMetrics API指标
     * @return 异常事件列表
     */
    List<AnomalyEvent> detectApiAnomalies(String tenantId, ApiMetrics apiMetrics);
    
    /**
     * 检测业务指标异常
     * 
     * @param tenantId 租户ID
     * @param businessMetrics 业务指标
     * @return 异常事件列表
     */
    List<AnomalyEvent> detectBusinessAnomalies(String tenantId, BusinessMetrics businessMetrics);
    
    /**
     * 计算指标均值
     * 
     * @param values 指标值列表
     * @return 均值
     */
    double calculateMean(List<Double> values);
    
    /**
     * 计算指标标准差
     * 
     * @param values 指标值列表
     * @param mean 均值
     * @return 标准差
     */
    double calculateStandardDeviation(List<Double> values, double mean);
}