package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.TenantRegisterRequest;
import com.ruoyi.saas.domain.TenantState;

/**
 * 审计服务接口
 * 用于记录系统审计日志
 * 
 * @author ruoyi
 */
public interface IAuditService {
    
    /**
     * 记录公司注册审计日志
     * @param tenantId 租户ID
     * @param request 注册请求信息
     */
    void logCompanyRegistered(String tenantId, TenantRegisterRequest request);
    
    /**
     * 记录公司注册失败审计日志
     * @param tenantId 租户ID（可能为null）
     * @param request 注册请求信息
     * @param errorMessage 错误信息
     */
    void logCompanyRegistrationFailed(String tenantId, TenantRegisterRequest request, String errorMessage);
    
    /**
     * 记录租户操作审计日志
     * @param tenantId 租户ID
     * @param operationType 操作类型
     * @param userId 用户ID
     * @param description 操作描述
     */
    void logTenantOperation(String tenantId, String operationType, Long userId, String description);
    
    /**
     * 记录租户状态转换审计日志
     * @param tenantId 租户ID
     * @param fromState 原状态
     * @param toState 目标状态
     * @param reason 转换原因
     */
    void logStateTransition(String tenantId, TenantState fromState, TenantState toState, String reason);
    
    /**
     * 记录租户资源访问审计日志
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @param resourceType 资源类型
     * @param resourceId 资源ID
     * @param action 操作类型
     * @param success 是否成功
     */
    void logResourceAccess(String tenantId, String userId, String resourceType, 
                          String resourceId, String action, boolean success);
    
    /**
     * 记录系统恢复审计日志
     * @param description 恢复描述信息
     */
    void logSystemRecovery(String description);
    
    /**
     * 记录系统崩溃审计日志
     * @param errorMessage 错误信息
     */
    void logSystemCrash(String errorMessage);
}