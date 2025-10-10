package com.ruoyi.saas.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.monitoring.TenantMonitoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 租户批量操作性能监控控制器
 * 提供批量操作性能监控数据的查询接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/batch/performance")
public class TenantBatchPerformanceController extends BaseController {

    private static final Logger logger = LoggerFactory.getLogger(TenantBatchPerformanceController.class);
    
    @Autowired
    private TenantMonitoringService tenantMonitoringService;
    
    /**
     * 获取租户批量操作性能摘要
     * 
     * @param tenantId 租户ID
     * @return 性能摘要数据
     */
    @GetMapping("/summary/{tenantId}")
    public AjaxResult getBatchPerformanceSummary(@PathVariable String tenantId) {
        try {
            Map<String, Object> performanceSummary = tenantMonitoringService.getBatchPerformanceSummary(tenantId);
            return AjaxResult.success(performanceSummary);
        } catch (Exception e) {
            logger.error("获取租户[{}]批量操作性能摘要失败", tenantId, e);
            return AjaxResult.error("获取性能摘要失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有租户批量操作性能统计
     * 
     * @param limit 返回数量限制
     * @return 租户性能统计列表
     */
    @GetMapping("/stats")
    public AjaxResult getAllTenantBatchStats(Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 20;
            }
            return AjaxResult.success(tenantMonitoringService.getAllTenantBatchPerformanceStats(limit));
        } catch (Exception e) {
            logger.error("获取租户批量操作性能统计失败", e);
            return AjaxResult.error("获取性能统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取批量操作慢查询列表
     * 
     * @param tenantId 租户ID（可选）
     * @param limit 返回数量限制
     * @return 慢查询列表
     */
    @GetMapping("/slow")
    public AjaxResult getSlowBatchOperations(String tenantId, Integer limit) {
        try {
            if (limit == null || limit <= 0) {
                limit = 50;
            }
            return AjaxResult.success(tenantMonitoringService.getSlowBatchOperations(tenantId, limit));
        } catch (Exception e) {
            logger.error("获取批量操作慢查询列表失败", e);
            return AjaxResult.error("获取慢查询列表失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取批量操作并发统计
     * 
     * @return 并发统计数据
     */
    @GetMapping("/concurrency")
    public AjaxResult getBatchConcurrencyStats() {
        try {
            return AjaxResult.success(tenantMonitoringService.getBatchConcurrencyStats());
        } catch (Exception e) {
            logger.error("获取批量操作并发统计失败", e);
            return AjaxResult.error("获取并发统计失败: " + e.getMessage());
        }
    }
}