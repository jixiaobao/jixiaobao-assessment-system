package com.ruoyi.saas.exception;

/**
 * 租户验证异常
 * 用于表示租户ID验证失败的情况
 *
 * @author ruoyi
 */
public class TenantValidationException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    // 租户ID
    private String tenantId;
    
    // 错误代码
    private String errorCode;
    
    /**
     * 构造函数
     * @param message 异常消息
     */
    public TenantValidationException(String message) {
        super(message);
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param cause 原始异常
     */
    public TenantValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param tenantId 租户ID
     */
    public TenantValidationException(String message, String tenantId) {
        super(message);
        this.tenantId = tenantId;
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param tenantId 租户ID
     * @param errorCode 错误代码
     */
    public TenantValidationException(String message, String tenantId, String errorCode) {
        super(message);
        this.tenantId = tenantId;
        this.errorCode = errorCode;
    }
    
    // getters and setters
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}