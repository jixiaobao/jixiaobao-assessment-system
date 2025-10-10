package com.ruoyi.saas.mapper;

import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.saas.domain.SaasPerformanceStats;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * SaaS性能监控统计Mapper接口
 * 
 * @author ruoyi
 */
@Mapper
public interface SaasPerformanceStatsMapper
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
     * 查询SaaS性能监控统计数量
     * 
     * @param saasPerformanceStats SaaS性能监控统计
     * @return 结果
     */
    public long countSaasPerformanceStats(SaasPerformanceStats saasPerformanceStats);

    /**
     * 分页查询SaaS性能监控统计列表
     * 
     * @param saasPerformanceStats SaaS性能监控统计
     * @param pageDomain 分页参数
     * @return SaaS性能监控统计集合
     */
    public List<SaasPerformanceStats> selectSaasPerformanceStatsPage(@Param("stats") SaasPerformanceStats saasPerformanceStats, @Param("page") PageDomain pageDomain);

    /**
     * 删除过期的性能监控数据
     * 
     * @param expireDate 过期日期
     * @return 结果
     */
    public int deleteExpiredStats(Date expireDate);

    /**
     * 查询租户性能统计汇总
     * 
     * @param tenantId 租户ID
     * @param startDate 开始日期
     * @return 性能统计汇总
     */
    public SaasPerformanceStats selectTenantPerformanceSummary(@Param("tenantId") String tenantId, @Param("startDate") Date startDate);

    /**
     * 查询慢查询记录
     * 
     * @param threshold 阈值（毫秒）
     * @param startDate 开始日期
     * @return 慢查询记录列表
     */
    public List<SaasPerformanceStats> selectSlowQueries(@Param("threshold") int threshold, @Param("startDate") Date startDate);
}