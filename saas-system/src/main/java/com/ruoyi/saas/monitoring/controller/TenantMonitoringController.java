package com.ruoyi.saas.monitoring.controller;

import com.ruoyi.common.core.domain.AjaxResult;
// 正确的BaseController路径
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.saas.monitoring.model.AlertRule;
import com.ruoyi.saas.monitoring.model.AlertRuleRequest;
import com.ruoyi.saas.monitoring.service.TenantMonitoringService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 租户监控控制器
 * 提供租户监控数据查询、告警规则管理等API接口
 *
 * @author ruoyi
 */
@Api(tags = "租户监控管理")
@RestController
@RequestMapping("/saas/monitoring")
public class TenantMonitoringController extends BaseController {

    @Autowired
    private TenantMonitoringService tenantMonitoringService;

    /**
     * 获取租户资源使用指标
     *
     * @param tenantId 租户ID
     * @return 资源使用指标数据
     */
    @ApiOperation("获取租户资源使用指标")
    @GetMapping("/resource-metrics/{tenantId}")
    public AjaxResult getResourceMetrics(@PathVariable("tenantId") String tenantId) {
        Map<String, Object> metrics = tenantMonitoringService.getResourceUsageOverview(tenantId);
        return AjaxResult.success(metrics);
    }

    /**
     * 获取租户API调用指标
     *
     * @param tenantId 租户ID
     * @return API调用指标数据
     */
    @ApiOperation("获取租户API调用指标")
    @GetMapping("/api-metrics/{tenantId}")
    public AjaxResult getApiMetrics(@PathVariable("tenantId") String tenantId,
                                   @RequestParam("startTime") Long startTime,
                                   @RequestParam("endTime") Long endTime) {
        Map<String, Object> metrics = tenantMonitoringService.getApiCallStatistics(tenantId, startTime, endTime);
        return AjaxResult.success(metrics);
    }

    /**
     * 获取租户监控仪表盘数据
     *
     * @param tenantId 租户ID
     * @return 仪表盘数据
     */
    @ApiOperation("获取租户监控仪表盘数据")
    @GetMapping("/dashboard/{tenantId}")
    public AjaxResult getDashboardData(@PathVariable("tenantId") String tenantId) {
        Object dashboardData = tenantMonitoringService.getDashboardData(tenantId);
        return AjaxResult.success(dashboardData);
    }

    /**
     * 查询租户告警规则列表
     *
     * @param tenantId 租户ID
     * @return 告警规则列表
     */
    @ApiOperation("查询租户告警规则列表")
    @GetMapping("/alert-rules/{tenantId}")
    public AjaxResult listAlertRules(@PathVariable("tenantId") String tenantId) {
        // 支持可选的查询参数
        Map<String, Object> params = new HashMap<>();
        // 可以根据请求参数添加过滤条件
        List<AlertRule> rules = tenantMonitoringService.listAlertRules(tenantId, params);
        return AjaxResult.success(rules);
    }

    /**
     * 创建告警规则
     *
     * @param tenantId 租户ID
     * @param request 告警规则请求
     * @return 创建结果
     */
    @ApiOperation("创建告警规则")
    @PostMapping("/alert-rules/{tenantId}")
    public AjaxResult createAlertRule(@PathVariable("tenantId") String tenantId, @RequestBody AlertRuleRequest request) {
        AlertRule createdRule = tenantMonitoringService.createAlertRule(tenantId, request);
        return AjaxResult.success(createdRule);
    }

    /**
     * 更新告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @param request 告警规则请求
     * @return 更新结果
     */
    @ApiOperation("更新告警规则")
    @PutMapping("/alert-rules/{tenantId}/{ruleId}")
    public AjaxResult updateAlertRule(@PathVariable("tenantId") String tenantId,
                                     @PathVariable("ruleId") String ruleId,
                                     @RequestBody AlertRuleRequest request) {
        AlertRule updatedRule = tenantMonitoringService.updateAlertRule(tenantId, ruleId, request);
        return AjaxResult.success(updatedRule);
    }

    /**
     * 删除告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @return 删除结果
     */
    @ApiOperation("删除告警规则")
    @DeleteMapping("/alert-rules/{tenantId}/{ruleId}")
    public AjaxResult deleteAlertRule(@PathVariable("tenantId") String tenantId,
                                     @PathVariable("ruleId") String ruleId) {
        int result = tenantMonitoringService.deleteAlertRule(tenantId, ruleId);
        return AjaxResult.success(result > 0);
    }

    /**
     * 获取租户历史监控数据
     *
     * @param tenantId 租户ID
     * @param metricName 指标名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param interval 时间间隔
     * @return 历史监控数据
     */
    @ApiOperation("获取租户历史资源指标")
    @GetMapping("/history/resource/{tenantId}")
    public AjaxResult getHistoricalResourceMetrics(@PathVariable("tenantId") String tenantId,
                                     @RequestParam("metricName") String metricName,
                                     @RequestParam("startTime") long startTime,
                                     @RequestParam("endTime") long endTime,
                                     @RequestParam("interval") int interval) {
        List<Map<String, Object>> historyData = tenantMonitoringService.getHistoricalResourceMetrics(tenantId, metricName, startTime, endTime, interval);
        return AjaxResult.success(historyData);
    }

    /**
     * 获取租户历史API指标
     *
     * @param tenantId 租户ID
     * @param metricName 指标名称
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param interval 时间间隔
     * @return 历史API指标数据
     */
    @ApiOperation("获取租户历史API指标")
    @GetMapping("/history/api/{tenantId}")
    public AjaxResult getHistoricalApiMetrics(@PathVariable("tenantId") String tenantId,
                                     @RequestParam("metricName") String metricName,
                                     @RequestParam("startTime") long startTime,
                                     @RequestParam("endTime") long endTime,
                                     @RequestParam("interval") int interval) {
        List<Map<String, Object>> historyData = tenantMonitoringService.getHistoricalApiMetrics(tenantId, metricName, startTime, endTime, interval);
        return AjaxResult.success(historyData);
    }

    /**
     * 手动触发租户指标收集
     *
     * @param tenantId 租户ID
     * @return 收集结果
     */
    @ApiOperation("手动触发租户指标收集")
    @PostMapping("/collect-metrics/{tenantId}")
    public AjaxResult collectMetrics(@PathVariable("tenantId") String tenantId) {
        boolean result = tenantMonitoringService.collectAndSaveMetrics(tenantId);
        return AjaxResult.success(result);
    }

    /**
     * 执行异常检测并生成告警
     *
     * @param tenantId 租户ID
     * @return 生成的告警数量
     */
    @ApiOperation("执行异常检测并生成告警")
    @PostMapping("/detect-anomalies/{tenantId}")
    public AjaxResult detectAnomalies(@PathVariable("tenantId") String tenantId) {
        int alertCount = tenantMonitoringService.performAnomalyDetectionAndAlert(tenantId);
        return AjaxResult.success(alertCount);
    }

    /**
     * 启用/禁用告警规则
     *
     * @param tenantId 租户ID
     * @param ruleId 规则ID
     * @param enabled 是否启用
     * @return 操作结果
     */
    @ApiOperation("启用/禁用告警规则")
    @PutMapping("/alert-rules/{tenantId}/{ruleId}/status")
    public AjaxResult updateAlertRuleStatus(@PathVariable("tenantId") String tenantId,
                                          @PathVariable("ruleId") String ruleId,
                                          @RequestParam("enabled") boolean enabled) {
        int result = tenantMonitoringService.enableAlertRule(tenantId, ruleId, enabled) ? 1 : 0;
        return AjaxResult.success(result > 0);
    }

    /**
     * 导出租户监控报告
     *
     * @param tenantId 租户ID
     * @param format 报告格式
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 报告URL
     */
    @ApiOperation("导出租户监控报告")
    @GetMapping("/export-report/{tenantId}")
    public AjaxResult exportMonitoringReport(@PathVariable("tenantId") String tenantId,
                                     @RequestParam("format") String format,
                                     @RequestParam("startTime") long startTime,
                                     @RequestParam("endTime") long endTime) {
        String reportUrl = tenantMonitoringService.exportMonitoringReport(tenantId, format, startTime, endTime);
        return AjaxResult.success(reportUrl);
    }
    
    /**
     * 获取所有租户资源使用概览
     *
     * @return 所有租户资源使用概览
     */
    @ApiOperation("获取所有租户资源使用概览")
    @GetMapping("/resource-overviews")
    public AjaxResult getAllTenantResourceOverviews() {
        List<Map<String, Object>> overviews = tenantMonitoringService.getAllTenantResourceOverviews();
        return AjaxResult.success(overviews);
    }
    
    /**
     * 对所有租户执行异常检测
     *
     * @return 检测结果统计
     */
    @ApiOperation("对所有租户执行异常检测")
    @PostMapping("/detect-anomalies/all")
    public AjaxResult detectAnomaliesForAllTenants() {
        Map<String, Integer> results = tenantMonitoringService.detectAnomaliesForAllTenants();
        return AjaxResult.success(results);
    }
}