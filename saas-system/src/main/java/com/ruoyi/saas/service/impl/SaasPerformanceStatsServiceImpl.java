package com.ruoyi.saas.service.impl;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.domain.SaasPerformanceStats;
import com.ruoyi.saas.mapper.SaasPerformanceStatsMapper;
import com.ruoyi.saas.service.ISaasPerformanceStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * SaaS性能监控统计Service业务层实现
 * 
 * @author ruoyi
 */
@Service
public class SaasPerformanceStatsServiceImpl implements ISaasPerformanceStatsService
{
    @Autowired
    private SaasPerformanceStatsMapper saasPerformanceStatsMapper;

    /**
     * 新增SaaS性能监控统计
     */
    @Override
    public int insertSaasPerformanceStats(SaasPerformanceStats saasPerformanceStats)
    {
        // 设置执行时间
        if (saasPerformanceStats.getExecutedAt() == null) {
            saasPerformanceStats.setExecutedAt(new Date());
        }
        return saasPerformanceStatsMapper.insertSaasPerformanceStats(saasPerformanceStats);
    }

    /**
     * 查询SaaS性能监控统计列表
     */
    @Override
    public List<SaasPerformanceStats> selectSaasPerformanceStatsList(SaasPerformanceStats saasPerformanceStats)
    {
        return saasPerformanceStatsMapper.selectSaasPerformanceStatsList(saasPerformanceStats);
    }

    /**
     * 查询SaaS性能监控统计列表（分页）
     */
    @Override
    public TableDataInfo selectSaasPerformanceStatsPage(SaasPerformanceStats saasPerformanceStats)
    {
        // 构建查询条件
        if (StringUtils.isNotBlank(saasPerformanceStats.getTenantId())) {
            saasPerformanceStats.setTenantId(saasPerformanceStats.getTenantId().trim());
        }
        
        // 查询数据
        long count = saasPerformanceStatsMapper.countSaasPerformanceStats(saasPerformanceStats);
        List<SaasPerformanceStats> list = saasPerformanceStatsMapper.selectSaasPerformanceStatsList(saasPerformanceStats);
        TableDataInfo dataInfo = new TableDataInfo();
        dataInfo.setRows(list);
        dataInfo.setTotal(count);
        return dataInfo;
    }

    /**
     * 清理过期的性能监控数据
     */
    @Override
    public int cleanExpiredStats(int days)
    {
        // 计算过期日期
        Date expireDate = new Date(System.currentTimeMillis() - days * 24L * 60 * 60 * 1000);
        return saasPerformanceStatsMapper.deleteExpiredStats(expireDate);
    }

    /**
     * 获取租户性能统计汇总
     */
    @Override
    public SaasPerformanceStats getTenantPerformanceSummary(String tenantId, int days)
    {
        // 计算起始日期
        Date startDate = new Date(System.currentTimeMillis() - days * 24L * 60 * 60 * 1000);
        return saasPerformanceStatsMapper.selectTenantPerformanceSummary(tenantId, startDate);
    }

    /**
     * 查询慢查询记录
     */
    @Override
    public List<SaasPerformanceStats> querySlowQueries(int threshold, int days) {
        // 计算开始日期
        Date startDate = new Date(System.currentTimeMillis() - days * 24L * 60 * 60 * 1000);
        return saasPerformanceStatsMapper.selectSlowQueries(threshold, startDate);
    }
    
    @Override
    public SaasPerformanceStats selectTenantPerformanceSummary(String tenantId, Date startDate) {
        return saasPerformanceStatsMapper.selectTenantPerformanceSummary(tenantId, startDate);
    }
    
    @Override
    public List<SaasPerformanceStats> selectSlowQueries(int threshold, Date startDate) {
        return saasPerformanceStatsMapper.selectSlowQueries(threshold, startDate);
    }
}