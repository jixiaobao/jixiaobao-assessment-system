package com.ruoyi.saas.exception;

/**
 * 租户禁用异常
 * 当租户已被禁用时抛出
 */
public class TenantDisabledException extends TenantRuntimeException {
    public TenantDisabledException(String message) {
        super(message);
    }
}