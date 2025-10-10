package com.ruoyi.saas.controller;

import com.ruoyi.saas.context.TenantContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 租户测试控制器
 * 用于验证租户上下文功能
 */
@RestController
@RequestMapping("/saas/test")
public class TenantTestController {

    /**
     * 获取当前租户信息
     * @return 当前租户ID
     */
    @GetMapping("/tenant")
    public String getCurrentTenant() {
        String tenantId = TenantContextHolder.getTenantId();
        boolean hasTenant = TenantContextHolder.hasTenantId();
        return "Current Tenant ID: " + tenantId + ", Has Tenant: " + hasTenant;
    }
}