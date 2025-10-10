package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.saas.domain.SaasPerformanceStats;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import com.ruoyi.saas.service.ISaasPerformanceStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * SaaS性能监控控制器
 * 提供性能监控数据的查询和管理接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/performance")
public class SaasPerformanceController extends BaseController {

    @Autowired
    private ISaasPerformanceStatsService performanceStatsService;
    
    @Autowired
    private TenantMonitoringService tenantMonitoringService;
    
    /**
     * 获取性能监控列表
     */
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('TENANT_ADMIN')")
    @GetMapping("/list")
    public TableDataInfo list(SaasPerformanceStats performanceStats) {
        startPage();
        List<SaasPerformanceStats> list = performanceStatsService.selectSaasPerformanceStatsList(performanceStats);
        return getDataTable(list);
    }
    
    /**
     * 导出性能监控列表
     */
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Log(title = "性能监控", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(SaasPerformanceStats performanceStats) {
        List<SaasPerformanceStats> list = performanceStatsService.selectSaasPerformanceStatsList(performanceStats);
        ExcelUtil<SaasPerformanceStats> util = new ExcelUtil<SaasPerformanceStats>(SaasPerformanceStats.class);
        return util.exportExcel(list, "性能监控数据");
    }
    
    /**
     * 获取租户性能摘要
     */
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('TENANT_ADMIN')")
    @GetMapping("/summary/{tenantId}")
    public AjaxResult getPerformanceSummary(@PathVariable("tenantId") String tenantId) {
        TenantMonitoringService.PerformanceSummary summary = tenantMonitoringService.getPerformanceSummary(tenantId);
        return AjaxResult.success(summary);
    }
    
    /**
     * 查询慢查询记录
     */
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('TENANT_ADMIN')")
    @GetMapping("/slow-queries")
    public TableDataInfo getSlowQueries(@RequestParam(defaultValue = "5000") int threshold) {
        startPage();
        // 计算7天前的日期
        Date startDate = new Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000);
        List<SaasPerformanceStats> slowQueries = performanceStatsService.selectSlowQueries(threshold, startDate);
        return getDataTable(slowQueries);
    }
    
    /**
     * 清理指定租户的性能指标缓存
     */
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @DeleteMapping("/cache/{tenantId}")
    public AjaxResult clearMetricCache(@PathVariable("tenantId") String tenantId) {
        tenantMonitoringService.clearMetricCache(tenantId);
        return AjaxResult.success("清理缓存成功");
    }
    
    /**
     * 获取指定租户的性能统计汇总
     */
    @PreAuthorize("hasRole('SUPER_ADMIN') or hasRole('TENANT_ADMIN')")
    @GetMapping("/tenant-summary/{tenantId}")
    public AjaxResult getTenantSummary(@PathVariable("tenantId") String tenantId) {
        // 计算30天前的日期
        Date startDate = new Date(System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000);
        SaasPerformanceStats summary = performanceStatsService.selectTenantPerformanceSummary(tenantId, startDate);
        return AjaxResult.success(summary);
    }
}