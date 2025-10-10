package com.ruoyi.saas.exception;

/**
 * 配额超限异常 - 当租户资源使用超过配额限制时抛出
 */
public class QuotaExceededException extends RuntimeException {
    
    public QuotaExceededException(String message) {
        super(message);
    }
    
    public QuotaExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}