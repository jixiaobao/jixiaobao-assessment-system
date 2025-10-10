package com.ruoyi.saas.exception;

/**
 * 租户基础运行时异常
 */
public class TenantRuntimeException extends RuntimeException {
    public TenantRuntimeException(String message) {
        super(message);
    }
}