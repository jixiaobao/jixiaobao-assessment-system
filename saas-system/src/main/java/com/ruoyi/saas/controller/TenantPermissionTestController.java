package com.ruoyi.saas.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.permission.StrictTenantPermissionChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.servlet.http.HttpServletRequest;

/**
 * 租户权限测试控制器
 * 用于验证不同角色的权限边界功能
 */
@RestController
@RequestMapping("/saas/permission")
public class TenantPermissionTestController extends BaseController {

    @Autowired
    private StrictTenantPermissionChecker permissionChecker;

    /**
     * 测试当前用户权限
     * @param request HTTP请求
     * @return 权限信息
     */
    @GetMapping("/test")
    public AjaxResult testPermission(HttpServletRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentTenantId = TenantContextHolder.getTenantId();
        String requestUri = request.getRequestURI();
        
        boolean hasPermission = permissionChecker.check(authentication, request);
        
        return AjaxResult.success()
                .put("currentTenantId", currentTenantId)
                .put("requestUri", requestUri)
                .put("hasPermission", hasPermission)
                .put("username", authentication != null ? authentication.getName() : "anonymous")
                .put("authorities", authentication != null ? authentication.getAuthorities() : "");
    }

    /**
     * 测试租户管理员权限边界
     * 租户管理员只能访问自己租户的数据
     * @param tenantId 要访问的租户ID
     * @return 访问结果
     */
    @GetMapping("/tenant/{tenantId}/admin-data")
    public AjaxResult testTenantAdminAccess(@PathVariable String tenantId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentTenantId = TenantContextHolder.getTenantId();
        
        // 直接在控制器中实现租户访问权限逻辑，避免依赖不存在的方法
        boolean canAccess = false;
        
        // 超级管理员可以访问所有租户
        if (authentication != null && authentication.getAuthorities() != null &&
            authentication.getAuthorities().stream().anyMatch(auth -> "ROLE_SUPER_ADMIN".equals(auth.getAuthority()))) {
            canAccess = true;
        } else {
            // 租户管理员和普通用户只能访问自己的租户
            canAccess = tenantId.equals(currentTenantId);
        }
        
        if (canAccess) {
            return AjaxResult.success("访问成功")
                    .put("currentTenantId", currentTenantId)
                    .put("targetTenantId", tenantId)
                    .put("message", "成功访问租户数据");
        } else {
            return AjaxResult.error("权限不足，无法访问该租户数据")
                    .put("currentTenantId", currentTenantId)
                    .put("targetTenantId", tenantId);
        }
    }

    /**
     * 测试超级管理员专用接口
     * 只有超级管理员可以访问此接口
     * @return 访问结果
     */
    @GetMapping("/admin/super-admin-only")
    public AjaxResult testSuperAdminOnly() {
        return AjaxResult.success("超级管理员访问成功")
                .put("message", "只有超级管理员能够访问此接口");
    }

    /**
     * 测试普通用户访问接口
     * @return 访问结果
     */
    @GetMapping("/user/normal-data")
    public AjaxResult testNormalUserData() {
        String currentTenantId = TenantContextHolder.getTenantId();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        return AjaxResult.success("普通用户访问成功")
                .put("currentTenantId", currentTenantId)
                .put("username", authentication != null ? authentication.getName() : "anonymous")
                .put("message", "普通用户成功访问数据");
    }
}