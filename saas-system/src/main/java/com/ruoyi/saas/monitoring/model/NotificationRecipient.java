package com.ruoyi.saas.monitoring.model;

import lombok.Data;

/**
 * 通知接收人类
 * 用于指定通知的接收人和通知渠道
 * 
 * @author ruoyi
 */
@Data
public class NotificationRecipient {
    private String id;              // 接收人ID
    private String name;            // 接收人姓名
    private String contactInfo;     // 联系方式（邮箱/手机号/微信ID等）
    private NotificationChannel channel; // 通知渠道
    private String tenantId;        // 租户ID（可为空，表示系统管理员）
    
    public NotificationRecipient() {
    }
    
    public NotificationRecipient(String name, String contactInfo, NotificationChannel channel) {
        this.name = name;
        this.contactInfo = contactInfo;
        this.channel = channel;
    }
    
    /**
     * 通知渠道枚举
     */
    public enum NotificationChannel {
        EMAIL,          // 邮件
        SMS,            // 短信
        WECHAT,         // 企业微信
        DINGTALK        // 钉钉
    }
    
    // 手动添加getter方法以确保编译通过
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getContactInfo() {
        return contactInfo;
    }
    
    public NotificationChannel getChannel() {
        return channel;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    // 添加缺少的setter方法
    public void setName(String name) {
        this.name = name;
    }
    
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }
    
    public void setChannel(NotificationChannel channel) {
        this.channel = channel;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public void setId(String id) {
        this.id = id;
    }
}