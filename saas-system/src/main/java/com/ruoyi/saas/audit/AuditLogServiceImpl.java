package com.ruoyi.saas.audit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 审计日志服务实现类
 * 提供审计日志记录的具体实现
 */
@Service
public class AuditLogServiceImpl implements AuditLogService {
    
    @Autowired
    private AuditLogRepository auditLogRepository;
    
    @Override
    public void logTenantDataDeletion(String tenantId) {
        // 创建审计日志对象
        AuditLog auditLog = new AuditLog();
        auditLog.setTenantId(tenantId);
        auditLog.setResourceType("TENANT_DATA");
        auditLog.setAction("DELETE"); // 使用action而不是operationType
        auditLog.setTimestamp(LocalDateTime.now()); // 使用timestamp而不是operationTime
        auditLog.setDetails("Tenant data deletion completed successfully"); // 使用details而不是description
        
        // 保存审计日志 (MyBatis Plus使用insert而不是save)
        auditLogRepository.insert(auditLog);
    }
}