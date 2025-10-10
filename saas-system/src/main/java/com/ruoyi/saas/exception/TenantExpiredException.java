package com.ruoyi.saas.exception;

/**
 * 租户过期异常
 * 当租户服务已过期时抛出
 */
public class TenantExpiredException extends TenantRuntimeException {
    public TenantExpiredException(String message) {
        super(message);
    }
}