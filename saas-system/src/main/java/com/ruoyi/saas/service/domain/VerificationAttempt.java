package com.ruoyi.saas.service.domain;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 验证码尝试记录类
 * 用于存储验证码信息、过期时间和尝试次数
 * 
 * @author ruoyi
 */
public class VerificationAttempt {
    private String code;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private int attemptCount;
    private LocalDateTime lastSendTime;
    
    /**
     * 创建验证码尝试记录
     * 默认15分钟过期
     */
    public VerificationAttempt(String code) {
        this(code, 15);
    }
    
    /**
     * 创建新的验证码尝试记录
     * @param code 验证码
     * @param expirationMinutes 过期时间（分钟）
     */
    public VerificationAttempt(String code, int expirationMinutes) {
        this.code = code;
        this.createdAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMinutes(expirationMinutes);
        this.attemptCount = 0;
        this.lastSendTime = LocalDateTime.now();
    }
    
    /**
     * 获取验证码
     */
    public String getCode() {
        return code;
    }
    
    /**
     * 获取创建时间
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    /**
     * 获取过期时间
     */
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    /**
     * 获取尝试次数
     */
    public int getAttemptCount() {
        return attemptCount;
    }
    
    /**
     * 获取最后发送时间
     */
    public LocalDateTime getLastSendTime() {
        return lastSendTime;
    }
    
    /**
     * 更新最后发送时间
     */
    public void updateLastSendTime() {
        this.lastSendTime = LocalDateTime.now();
    }
    
    /**
     * 增加尝试次数
     */
    public void incrementAttemptCount() {
        this.attemptCount++;
    }
    
    /**
     * 检查验证码是否过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
    
    /**
     * 检查是否可以再次发送（根据时间间隔）
     * @param minIntervalMinutes 最小间隔时间（分钟）
     */
    public boolean canResend(int minIntervalMinutes) {
        return LocalDateTime.now().isAfter(lastSendTime.plusMinutes(minIntervalMinutes));
    }
    
    /**
     * 检查发送频率限制是否过期
     * 默认检查60秒间隔
     */
    public boolean hasRateLimitExpired() {
        return hasRateLimitExpired(60);
    }
    
    /**
     * 检查发送频率限制是否过期
     */
    public boolean hasRateLimitExpired(int secondsInterval) {
        return Duration.between(lastSendTime, LocalDateTime.now()).getSeconds() >= secondsInterval;
    }
}