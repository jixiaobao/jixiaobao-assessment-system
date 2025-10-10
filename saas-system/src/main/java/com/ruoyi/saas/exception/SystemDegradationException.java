package com.ruoyi.saas.exception;

/**
 * 系统降级异常
 * 当系统因各种原因进入降级模式时抛出此异常
 */
public class SystemDegradationException extends RuntimeException {
    
    /**
     * 降级代码，用于标识具体的降级原因
     */
    private String degradationCode;
    
    /**
     * 构造函数
     * @param message 异常消息
     */
    public SystemDegradationException(String message) {
        super(message);
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param degradationCode 降级代码
     */
    public SystemDegradationException(String message, String degradationCode) {
        super(message);
        this.degradationCode = degradationCode;
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param cause 异常原因
     */
    public SystemDegradationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * 构造函数
     * @param message 异常消息
     * @param degradationCode 降级代码
     * @param cause 异常原因
     */
    public SystemDegradationException(String message, String degradationCode, Throwable cause) {
        super(message, cause);
        this.degradationCode = degradationCode;
    }
    
    /**
     * 获取降级代码
     * @return 降级代码
     */
    public String getDegradationCode() {
        return degradationCode;
    }
    
    /**
     * 设置降级代码
     * @param degradationCode 降级代码
     */
    public void setDegradationCode(String degradationCode) {
        this.degradationCode = degradationCode;
    }
}