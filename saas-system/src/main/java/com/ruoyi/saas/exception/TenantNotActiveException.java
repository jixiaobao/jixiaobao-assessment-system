package com.ruoyi.saas.exception;

/**
 * 租户未激活异常
 * 当租户账号未激活或已被禁用时抛出
 */
public class TenantNotActiveException extends RuntimeException {
    
    public TenantNotActiveException(String message) {
        super(message);
    }
    
    public TenantNotActiveException(String message, Throwable cause) {
        super(message, cause);
    }
}