package com.ruoyi.saas.exception;

/**
 * 账号锁定异常
 * 当用户登录失败次数过多，账号被临时锁定时抛出
 */
public class AccountLockedException extends RuntimeException {
    
    public AccountLockedException(String message) {
        super(message);
    }
    
    public AccountLockedException(String message, Throwable cause) {
        super(message, cause);
    }
}