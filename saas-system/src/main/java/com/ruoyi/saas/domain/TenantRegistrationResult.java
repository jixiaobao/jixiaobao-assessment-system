package com.ruoyi.saas.domain;

/**
 * 租户注册结果类
 * 用于返回租户注册的处理结果
 * 
 * @author ruoyi
 */
public class TenantRegistrationResult {
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 管理员用户ID
     */
    private Long adminUserId;
    
    /**
     * 注册是否成功
     */
    private boolean success;
    
    /**
     * 结果消息
     */
    private String message;
    
    /**
     * 构造函数
     */
    public TenantRegistrationResult(String tenantId, Long adminUserId, boolean success, String message) {
        this.tenantId = tenantId;
        this.adminUserId = adminUserId;
        this.success = success;
        this.message = message;
    }
    
    /**
     * 创建成功结果
     */
    public static TenantRegistrationResult success(String tenantId, Long adminUserId, String message) {
        return new TenantRegistrationResult(tenantId, adminUserId, true, message);
    }
    
    /**
     * 创建失败结果
     */
    public static TenantRegistrationResult failure(String message) {
        return new TenantRegistrationResult(null, null, false, message);
    }
    
    // Getters
    
    public String getTenantId() {
        return tenantId;
    }
    
    public Long getAdminUserId() {
        return adminUserId;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public String getMessage() {
        return message;
    }
    
    @Override
    public String toString() {
        return "TenantRegistrationResult{" +
                "tenantId='" + tenantId + '\'' +
                ", adminUserId=" + adminUserId +
                ", success=" + success +
                ", message='" + message + '\'' +
                '}';
    }
}