package com.ruoyi.saas.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;


import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.saas.domain.TenantQuota;
import com.ruoyi.saas.monitoring.AdvancedTenantQuotaManager;
import com.ruoyi.saas.monitoring.ResourceType;
import com.ruoyi.saas.service.ITenantQuotaService;

/**
 * 租户资源管理控制器 - 轻量级设计，支持按需功能
 * 提供租户资源配额管理和监控功能
 */
@RestController
@RequestMapping("/saas/quota")
@ConditionalOnProperty(name = "saas.resource-quota.enabled", havingValue = "true")
public class TenantResourceController extends BaseController {
    
    @Autowired
    private AdvancedTenantQuotaManager advancedTenantQuotaManager;
    
    @Autowired
    private ITenantQuotaService tenantQuotaService;
    
    /**
     * 获取租户资源配额列表
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:resource:list')")
    @GetMapping("/list")
    public TableDataInfo list(TenantQuota tenantQuota) {
        startPage();
        List<TenantQuota> list = tenantQuotaService.selectTenantQuotaList(tenantQuota);
        return getDataTable(list);
    }
    
    /**
     * 导出租户资源配额列表
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:resource:export')")
    @PostMapping("/export")
    public void export(HttpServletResponse response, TenantQuota tenantQuota) {
        List<TenantQuota> list = tenantQuotaService.selectTenantQuotaList(tenantQuota);
        ExcelUtil<TenantQuota> util = new ExcelUtil<TenantQuota>(TenantQuota.class);
        util.exportExcel(response, list, "租户资源配额数据");
    }
    
    /**
     * 获取租户资源配额详细信息
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:resource:query')")
    @GetMapping("/detail/{id}")
    public AjaxResult detail(@PathVariable("id") Long id) {
        return AjaxResult.success(tenantQuotaService.selectTenantQuotaById(id));
    }
    
    /**
     * 修改租户资源配额
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:resource:edit')")
    @PutMapping("/edit")
    public AjaxResult edit(@RequestBody TenantQuota tenantQuota) {
        return toAjax(tenantQuotaService.updateTenantQuota(tenantQuota));
    }
    
    /**
     * 获取租户资源使用情况
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:resource:usage')")
    @GetMapping("/usage/{tenantId}")
    public AjaxResult getResourceUsage(@PathVariable("tenantId") Long tenantId) {
        try {
            Map<String, Object> usageInfo = advancedTenantQuotaManager.getResourceUsageInfo(tenantId.toString());
            return AjaxResult.success(usageInfo);
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }
    
    /**
     * 获取支持的资源类型列表
     */
    @GetMapping("/resource-types")
    public AjaxResult getResourceTypes() {
        List<Map<String, Object>> types = new ArrayList<>();
        
        // 只返回核心指标，如果配置了核心模式
        boolean coreOnly = tenantQuotaService.isCoreMetricsOnly();
        
        for (ResourceType type : ResourceType.values()) {
            // 如果是核心模式且不是核心指标，则跳过
            if (coreOnly && !type.isCoreMetric()) {
                continue;
            }
            
            Map<String, Object> typeInfo = new HashMap<>();
            typeInfo.put("code", type.name());
            typeInfo.put("name", type.getName());
            typeInfo.put("unit", type.getUnit());
            typeInfo.put("isCore", type.isCoreMetric());
            
            types.add(typeInfo);
        }
        
        return AjaxResult.success(types);
    }
    

}