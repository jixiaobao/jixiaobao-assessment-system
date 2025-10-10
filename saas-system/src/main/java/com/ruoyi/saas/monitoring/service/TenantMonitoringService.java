package com.ruoyi.saas.monitoring.service;

import com.ruoyi.saas.monitoring.model.AlertRule;

import java.util.List;
import java.util.Map;

/**
 * 租户监控服务接口
 * 提供租户监控数据查询、告警规则管理等核心功能
 *
 * @author ruoyi
 */
public interface TenantMonitoringService {
    
    /**
     * 获取租户资源使用概览
     *
     * @param tenantId 租户ID
     * @return 资源使用指标数据
     */
    Map<String, Object> getResourceUsageOverview(String tenantId);
    
    /**
     * 获取租户API调用统计
     *
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return API调用指标数据
     */
    Map<String, Object> getApiCallStatistics(String tenantId, Long startTime, Long endTime);
    
    /**
     * 获取租户监控仪表盘数据
     *
     * @param tenantId 租户ID
     * @return 仪表盘数据
     */
    Object getDashboardData(String tenantId);
    
    /**
     * 收集并保存租户指标
     *
     * @param tenantId 租户ID
     * @return 是否成功
     */
    boolean collectAndSaveMetrics(String tenantId);
    
    /**
     * 获取租户历史资源指标
     *
     * @param tenantId 租户ID
     * @param metricName 指标名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param interval 时间间隔（秒）
     * @return 历史资源指标数据
     */
    List<Map<String, Object>> getHistoricalResourceMetrics(String tenantId, String metricName, long startTime, long endTime, int interval);
    
    /**
     * 获取租户历史API指标
     *
     * @param tenantId 租户ID
     * @param metricName 指标名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param interval 时间间隔（秒）
     * @return 历史API指标数据
     */
    List<Map<String, Object>> getHistoricalApiMetrics(String tenantId, String metricName, long startTime, long endTime, int interval);
    
    /**
     * 查询租户告警规则列表
     *
     * @param tenantId 租户ID
     * @param params 查询参数
     * @return 告警规则列表
     */
    List<AlertRule> listAlertRules(String tenantId, Map<String, Object> params);
    
    /**
     * 创建告警规则
     *
     * @param tenantId 租户ID
     * @param request 告警规则请求
     * @return 创建的告警规则
     */
    AlertRule createAlertRule(String tenantId, com.ruoyi.saas.monitoring.model.AlertRuleRequest request);
    
    /**
     * 更新告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @param request 告警规则请求
     * @return 更新后的告警规则
     */
    AlertRule updateAlertRule(String tenantId, String ruleId, com.ruoyi.saas.monitoring.model.AlertRuleRequest request);
    
    /**
     * 删除告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @return 是否删除成功
     */
    int deleteAlertRule(String tenantId, String ruleId);
    
    /**
     * 执行异常检测并生成告警
     *
     * @param tenantId 租户ID
     * @return 生成的告警数量
     */
    int performAnomalyDetectionAndAlert(String tenantId);
    
    /**
     * 清理过期监控数据
     *
     * @param retentionDays 保留天数
     * @return 清理的数据量
     */
    int cleanupExpiredData(int retentionDays);
    
    /**
     * 启用/禁用告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @param enabled 是否启用
     * @return 是否操作成功
     */
    boolean enableAlertRule(String tenantId, String ruleId, boolean enabled);
    
    /**
     * 禁用告警规则
     *
     * @param ruleId 规则ID
     * @return 是否禁用成功
     */
    boolean disableAlertRule(String ruleId);
    
    /**
     * 导出租户监控报告
     *
     * @param tenantId 租户ID
     * @param format 报告格式
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 报告URL
     */
    String exportMonitoringReport(String tenantId, String format, long startTime, long endTime);
    
    /**
     * 获取所有租户的资源使用概览
     *
     * @return 多租户资源使用概览
     */
    List<Map<String, Object>> getAllTenantResourceOverviews();
    
    /**
     * 对所有租户执行异常检测
     *
     * @return 检测结果统计
     */
    Map<String, Integer> detectAnomaliesForAllTenants();
}