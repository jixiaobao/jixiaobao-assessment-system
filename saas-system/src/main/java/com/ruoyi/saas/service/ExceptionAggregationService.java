package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.ExceptionRecord;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 异常聚合分析服务接口
 * 用于记录、分析和聚合租户级异常信息
 */
public interface ExceptionAggregationService {

    /**
     * 记录异常信息
     * @param ex 异常对象
     * @param request HTTP请求对象
     * @param tenantId 租户ID
     */
    void recordException(Exception ex, HttpServletRequest request, String tenantId);

    /**
     * 获取异常统计数据
     * @param tenantId 租户ID，可以为null表示全部租户
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常统计数据
     */
    Map<String, Object> getExceptionStatistics(String tenantId, Date startTime, Date endTime);

    /**
     * 获取异常趋势数据
     * @param tenantId 租户ID，可以为null表示全部租户
     * @param days 统计天数
     * @return 异常趋势数据
     */
    List<Map<String, Object>> getExceptionTrend(String tenantId, int days);

    /**
     * 获取异常详情列表
     * @param tenantId 租户ID，可以为null表示全部租户
     * @param exceptionType 异常类型，可以为null
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 异常记录列表
     */
    List<ExceptionRecord> getExceptionRecords(String tenantId, String exceptionType, 
                                            Date startTime, Date endTime, 
                                            int pageNum, int pageSize);

    /**
     * 生成异常分析报告
     * @param tenantId 租户ID，可以为null表示全部租户
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 异常分析报告
     */
    Map<String, Object> generateExceptionReport(String tenantId, Date startTime, Date endTime);

    /**
     * 清理过期的异常记录
     * @param days 保留天数
     */
    void cleanupOldRecords(int days);
}