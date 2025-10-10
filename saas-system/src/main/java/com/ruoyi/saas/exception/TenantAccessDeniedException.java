package com.ruoyi.saas.exception;

/**
 * 租户访问拒绝异常
 */
public class TenantAccessDeniedException extends TenantRuntimeException {
    public TenantAccessDeniedException(String message) {
        super(message);
    }
}