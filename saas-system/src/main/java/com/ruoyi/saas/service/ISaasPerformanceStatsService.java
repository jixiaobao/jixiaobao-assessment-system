package com.ruoyi.saas.service;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.domain.SaasPerformanceStats;

import java.util.Date;
import java.util.List;

/**
 * SaaS性能监控统计Service接口
 * 
 * @author ruoyi
 */
public interface ISaasPerformanceStatsService
{
    /**
     * 新增SaaS性能监控统计
     * 
     * @param saasPerformanceStats SaaS性能监控统计
     * @return 结果
     */
    public int insertSaasPerformanceStats(SaasPerformanceStats saasPerformanceStats);

    /**
     * 查询SaaS性能监控统计列表
     * 
     * @param saasPerformanceStats SaaS性能监控统计
     * @return SaaS性能监控统计集合
     */
    public List<SaasPerformanceStats> selectSaasPerformanceStatsList(SaasPerformanceStats saasPerformanceStats);

    /**
     * 查询SaaS性能监控统计列表（分页）
     * 
     * @param saasPerformanceStats SaaS性能监控统计
     * @return SaaS性能监控统计分页数据
     */
    public TableDataInfo selectSaasPerformanceStatsPage(SaasPerformanceStats saasPerformanceStats);

    /**
     * 清理过期的性能监控数据
     * 
     * @param days 保留天数
     * @return 清理的记录数
     */
    public int cleanExpiredStats(int days);

    /**
     * 获取租户性能统计汇总
     * 
     * @param tenantId 租户ID
     * @param days 统计天数
     * @return 性能统计汇总
     */
    public SaasPerformanceStats getTenantPerformanceSummary(String tenantId, int days);
    
    /**
     * 查询租户性能统计汇总（按日期范围）
     * 
     * @param tenantId 租户ID
     * @param startDate 开始日期
     * @return 性能统计汇总
     */
    public SaasPerformanceStats selectTenantPerformanceSummary(String tenantId, Date startDate);

    /**
     * 查询慢查询记录
     * 
     * @param threshold 阈值（毫秒）
     * @param days 统计天数
     * @return 慢查询记录列表
     */
    public List<SaasPerformanceStats> querySlowQueries(int threshold, int days);
    
    /**
     * 查询慢查询记录（按日期范围）
     * 
     * @param threshold 阈值（毫秒）
     * @param startDate 开始日期
     * @return 慢查询记录列表
     */
    public List<SaasPerformanceStats> selectSlowQueries(int threshold, Date startDate);
}