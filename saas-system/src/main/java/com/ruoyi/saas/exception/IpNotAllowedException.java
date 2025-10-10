package com.ruoyi.saas.exception;

/**
 * IP不允许异常
 * 当用户尝试从不在IP白名单中的地址登录时抛出
 */
public class IpNotAllowedException extends RuntimeException {
    
    public IpNotAllowedException(String message) {
        super(message);
    }
    
    public IpNotAllowedException(String message, Throwable cause) {
        super(message, cause);
    }
}