package com.ruoyi.saas.exception;

/**
 * 加密异常
 * 用于表示加密或解密过程中的错误
 */
public class EncryptionException extends RuntimeException {
    public EncryptionException(String message) {
        super(message);
    }
    
    public EncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}