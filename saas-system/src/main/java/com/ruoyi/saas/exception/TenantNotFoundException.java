package com.ruoyi.saas.exception;

/**
 * 租户未找到异常
 */
public class TenantNotFoundException extends TenantRuntimeException {
    public TenantNotFoundException(String message) {
        super(message);
    }
}