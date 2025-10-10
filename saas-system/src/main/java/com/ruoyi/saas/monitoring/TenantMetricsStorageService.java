package com.ruoyi.saas.monitoring;

import java.util.List;
import java.util.Map;

/**
 * 租户指标存储服务接口
 * 负责存储、查询和管理租户级别的连接池指标数据
 * 
 * @author ruoyi
 */
public interface TenantMetricsStorageService {
    
    /**
     * 存储租户连接池指标
     * 
     * @param metrics 租户连接池指标对象
     */
    void storeMetrics(TenantConnectionPoolMetrics metrics);
    
    /**
     * 批量存储租户连接池指标
     * 
     * @param metricsList 租户连接池指标列表
     */
    void storeMetricsBatch(List<TenantConnectionPoolMetrics> metricsList);
    
    /**
     * 获取指定租户的最新指标
     * 
     * @param tenantId 租户ID
     * @return 最新的租户连接池指标，如果不存在则返回null
     */
    TenantConnectionPoolMetrics getLatestMetricsByTenant(String tenantId);
    
    /**
     * 获取所有租户的最新指标
     * 
     * @return 租户ID到最新指标的映射
     */
    Map<String, TenantConnectionPoolMetrics> getAllLatestMetrics();
    
    /**
     * 获取指定租户在时间范围内的指标历史数据
     * 
     * @param tenantId 租户ID
     * @param startTime 开始时间戳（毫秒）
     * @param endTime 结束时间戳（毫秒）
     * @return 时间范围内的指标列表
     */
    List<TenantConnectionPoolMetrics> getMetricsHistoryByTenant(String tenantId, long startTime, long endTime);
    
    /**
     * 获取租户连接池指标统计摘要
     * 
     * @param tenantId 租户ID
     * @param startTime 开始时间戳（毫秒）
     * @param endTime 结束时间戳（毫秒）
     * @return 指标统计摘要
     */
    TenantMetricsSummary getMetricsSummary(String tenantId, long startTime, long endTime);
    
    /**
     * 清理指定时间之前的历史指标数据
     * 
     * @param beforeTime 时间戳（毫秒）
     * @return 清理的数据条数
     */
    int cleanupExpiredMetrics(long beforeTime);
    
    /**
     * 获取历史业务指标数据
     * 
     * @param tenantId 租户ID
     * @param metricType 指标类型
     * @param startTime 开始时间戳（毫秒）
     * @param endTime 结束时间戳（毫秒）
     * @param limit 限制返回数量
     * @return 历史指标数据列表
     */
    List<?> getHistoricalBusinessMetrics(String tenantId, String metricType, long startTime, long endTime, int limit);
    
    /**
     * 检查租户连接池是否存在异常
     * 
     * @param tenantId 租户ID
     * @return 异常信息列表，如果没有异常则返回空列表
     */
    List<String> checkForAnomalies(String tenantId);
}