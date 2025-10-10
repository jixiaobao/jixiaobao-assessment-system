package com.ruoyi.saas.domain.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 邮箱验证码响应DTO
 * 用于封装邮箱验证码发送响应结果
 * 
 * @author ruoyi
 */
public class EmailCodeResponseDTO {
    
    /**
     * 邮箱地址
     */
    private String email;
    
    /**
     * 是否发送成功
     */
    private boolean success;
    
    /**
     * 消息内容
     */
    private String message;
    
    /**
     * 验证码有效期（秒）
     */
    private int expireSeconds;
    
    /**
     * 发送时间
     */
    private String sendTime;
    
    /**
     * 倒计时开始时间戳
     */
    private long startTime;
    
    /**
     * 构造成功响应
     * @param email 邮箱地址
     * @param expireSeconds 过期时间（秒）
     * @return 响应对象
     */
    public static EmailCodeResponseDTO success(String email, int expireSeconds) {
        EmailCodeResponseDTO response = new EmailCodeResponseDTO();
        response.setEmail(email);
        response.setSuccess(true);
        response.setMessage("验证码已发送，请注意查收");
        response.setExpireSeconds(expireSeconds);
        response.setSendTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        response.setStartTime(System.currentTimeMillis());
        return response;
    }
    
    /**
     * 构造失败响应
     * @param email 邮箱地址
     * @param message 失败消息
     * @return 响应对象
     */
    public static EmailCodeResponseDTO fail(String email, String message) {
        EmailCodeResponseDTO response = new EmailCodeResponseDTO();
        response.setEmail(email);
        response.setSuccess(false);
        response.setMessage(message);
        response.setSendTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return response;
    }
    
    // getter and setter
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public int getExpireSeconds() {
        return expireSeconds;
    }
    
    public void setExpireSeconds(int expireSeconds) {
        this.expireSeconds = expireSeconds;
    }
    
    public String getSendTime() {
        return sendTime;
    }
    
    public void setSendTime(String sendTime) {
        this.sendTime = sendTime;
    }
    
    public long getStartTime() {
        return startTime;
    }
    
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }
}