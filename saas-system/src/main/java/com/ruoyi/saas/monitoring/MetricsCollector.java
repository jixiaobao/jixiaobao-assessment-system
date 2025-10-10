package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.monitoring.model.ApiMetrics;
import com.ruoyi.saas.monitoring.model.BusinessMetrics;
import com.ruoyi.saas.monitoring.model.ResourceMetrics;

/**
 * 指标收集器接口
 * 定义收集各类指标的方法
 * 
 * @author ruoyi
 */
public interface MetricsCollector {
    
    /**
     * 收集资源使用指标
     * 
     * @param tenantId 租户ID
     * @return 资源使用指标
     */
    ResourceMetrics collectResourceMetrics(String tenantId);
    
    /**
     * 收集API调用指标
     * 
     * @param tenantId 租户ID
     * @return API调用指标
     */
    ApiMetrics collectApiMetrics(String tenantId);
    
    /**
     * 收集业务指标
     * 
     * @param tenantId 租户ID
     * @return 业务指标
     */
    BusinessMetrics collectBusinessMetrics(String tenantId);
}