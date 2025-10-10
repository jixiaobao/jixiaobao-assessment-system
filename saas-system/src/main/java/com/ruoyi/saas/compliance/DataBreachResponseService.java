package com.ruoyi.saas.compliance;

import org.springframework.stereotype.Service;

/**
 * 数据泄露应急响应服务接口
 * 提供数据泄露检测、分析和响应的方法
 */
@Service
public interface DataBreachResponseService {
    
    /**
     * 检测数据泄露事件
     * @param tenantId 租户ID
     * @param detectionParameters 检测参数
     * @return 泄露检测结果
     */
    boolean detectDataBreach(String tenantId, Object detectionParameters);
    
    /**
     * 分析数据泄露事件
     * @param tenantId 租户ID
     * @param breachId 泄露事件ID
     * @return 泄露分析报告
     */
    Object analyzeDataBreach(String tenantId, String breachId);
    
    /**
     * 响应数据泄露事件
     * @param tenantId 租户ID
     * @param breachId 泄露事件ID
     * @return 响应执行结果
     */
    boolean respondToDataBreach(String tenantId, String breachId);
    
    /**
     * 通知租户数据泄露事件
     * @param tenantId 租户ID
     * @param breachDetails 泄露详情
     * @return 通知结果
     */
    boolean notifyTenantOfBreach(String tenantId, Object breachDetails);
}