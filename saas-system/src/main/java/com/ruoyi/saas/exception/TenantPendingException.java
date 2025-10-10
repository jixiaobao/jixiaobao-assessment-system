package com.ruoyi.saas.exception;

/**
 * 租户待审核异常
 * 当租户处于待审核状态时抛出
 */
public class TenantPendingException extends TenantRuntimeException {
    public TenantPendingException(String message) {
        super(message);
    }
}