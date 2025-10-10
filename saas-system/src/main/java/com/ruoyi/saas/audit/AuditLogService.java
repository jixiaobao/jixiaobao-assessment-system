package com.ruoyi.saas.audit;

import org.springframework.stereotype.Service;

/**
 * 审计日志服务接口
 * 提供审计日志相关的服务方法
 */
@Service
public interface AuditLogService {
    
    /**
     * 记录租户数据删除操作
     * @param tenantId 租户ID
     */
    void logTenantDataDeletion(String tenantId);
}