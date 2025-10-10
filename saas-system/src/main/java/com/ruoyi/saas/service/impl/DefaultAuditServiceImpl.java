package com.ruoyi.saas.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ruoyi.saas.domain.TenantRegisterRequest;
import com.ruoyi.saas.domain.TenantState;
import com.ruoyi.saas.service.IAuditService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 默认审计服务实现
 * 提供系统审计日志记录功能
 * 
 * @author ruoyi
 */
@Service
public class DefaultAuditServiceImpl implements IAuditService {
    
    private static final Logger log = LoggerFactory.getLogger(DefaultAuditServiceImpl.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 记录公司注册审计日志
     */
    @Override
    public void logCompanyRegistered(String tenantId, TenantRegisterRequest request) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[公司注册成功]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 租户ID: ").append(tenantId)
                .append(" 公司名称: ").append(request.getCompanyName())
                .append(" 联系人: ").append(request.getContactName())
                .append(" 联系电话: ").append(request.getContactPhone())
                .append(" 联系邮箱: ").append(request.getContactEmail());
        
        log.info(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildAuditLog(tenantId, "REGISTER_SUCCESS", request));
    }
    
    /**
     * 记录公司注册失败审计日志
     */
    @Override
    public void logCompanyRegistrationFailed(String tenantId, TenantRegisterRequest request, String errorMessage) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[公司注册失败]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 租户ID: ").append(tenantId != null ? tenantId : "未生成")
                .append(" 公司名称: ").append(request != null ? request.getCompanyName() : "未知")
                .append(" 错误信息: ").append(errorMessage);
        
        log.error(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildAuditLog(tenantId, "REGISTER_FAILURE", errorMessage));
    }
    
    /**
     * 记录租户操作审计日志
     */
    @Override
    public void logTenantOperation(String tenantId, String operationType, Long userId, String description) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[租户操作]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 租户ID: ").append(tenantId)
                .append(" 操作类型: ").append(operationType)
                .append(" 操作用户ID: ").append(userId)
                .append(" 描述: ").append(description);
        
        log.info(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildTenantOperationLog(tenantId, operationType, userId, description));
    }
    
    /**
     * 记录租户状态转换审计日志
     */
    @Override
    public void logStateTransition(String tenantId, TenantState fromState, TenantState toState, String reason) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[租户状态转换]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 租户ID: ").append(tenantId)
                .append(" 从状态: ").append(fromState)
                .append(" 到状态: ").append(toState)
                .append(" 原因: ").append(reason);
        
        log.info(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildStateTransitionLog(tenantId, fromState, toState, reason));
    }
    
    /**
     * 记录租户资源访问审计日志
     */
    @Override
    public void logResourceAccess(String tenantId, String userId, String resourceType, 
                                 String resourceId, String action, boolean success) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[租户资源访问]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 租户ID: ").append(tenantId)
                .append(" 用户ID: ").append(userId)
                .append(" 资源类型: ").append(resourceType)
                .append(" 资源ID: ").append(resourceId)
                .append(" 操作: ").append(action)
                .append(" 结果: ").append(success ? "成功" : "失败");
        
        if (success) {
            log.info(logBuilder.toString());
        } else {
            log.warn(logBuilder.toString());
        }
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildResourceAccessLog(tenantId, userId, resourceType, resourceId, action, success));
    }

    /**
     * 记录系统恢复审计日志
     * @param description 恢复描述信息
     */
    @Override
    public void logSystemRecovery(String description) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[系统恢复]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 描述: ").append(description);
        
        log.info(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildSystemRecoveryLog(description));
    }

    /**
     * 记录系统崩溃审计日志
     * @param errorMessage 错误信息
     */
    @Override
    public void logSystemCrash(String errorMessage) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("[系统崩溃]")
                .append(" 时间: ").append(formatter.format(LocalDateTime.now()))
                .append(" 错误信息: ").append(errorMessage);
        
        log.error(logBuilder.toString());
        
        // 实际项目中这里应该将审计日志保存到数据库
        // 例如：auditLogMapper.insertAuditLog(buildSystemCrashLog(errorMessage));
    }
}