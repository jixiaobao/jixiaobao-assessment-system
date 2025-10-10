package com.ruoyi.saas.exception;

/**
 * 租户未激活异常
 */
public class TenantInactiveException extends TenantRuntimeException {
    private static final long serialVersionUID = 1L;
    
    public TenantInactiveException(String message) {
        super(message);
    }
}