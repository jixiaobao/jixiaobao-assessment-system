package com.ruoyi.saas.monitoring.model;

import lombok.Data;

/**
 * 通知内容类
 * 用于构建不同渠道的通知内容
 * 
 * @author ruoyi
 */
@Data
public class NotificationContent {
    private String subject;         // 邮件/消息主题
    private String body;            // 邮件/消息正文
    private String smsContent;      // SMS短信内容
    private String wechatTemplateId; // 微信模板ID
    private String dingtalkMsgtype;  // 钉钉消息类型
    
    public NotificationContent() {
    }
    
    public NotificationContent(String subject, String body) {
        this.subject = subject;
        this.body = body;
        // 默认将主题和部分正文作为短信内容
        this.smsContent = subject + "：" + (body.length() > 50 ? body.substring(0, 50) + "..." : body);
    }
    
    // 手动添加必要的getter和setter方法
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }
    
    public String getSmsContent() {
        return smsContent;
    }
    
    public void setSmsContent(String smsContent) {
        this.smsContent = smsContent;
    }
    
    public String getWechatTemplateId() {
        return wechatTemplateId;
    }
    
    public void setWechatTemplateId(String wechatTemplateId) {
        this.wechatTemplateId = wechatTemplateId;
    }
    
    public String getDingtalkMsgtype() {
        return dingtalkMsgtype;
    }
    
    public void setDingtalkMsgtype(String dingtalkMsgtype) {
        this.dingtalkMsgtype = dingtalkMsgtype;
    }
    
    // 兼容性方法：设置邮件内容，实际上设置的是body
    public void setEmailContent(String emailContent) {
        this.body = emailContent;
    }
    
    // 兼容性方法：设置标题，实际上设置的是subject
    public void setTitle(String title) {
        this.subject = title;
    }
    
    // 兼容性方法：设置微信内容，实际上设置的是body
    public void setWechatContent(String wechatContent) {
        this.body = wechatContent;
    }
    
    // 兼容性方法：设置钉钉内容，实际上设置的是body
    public void setDingtalkContent(String dingtalkContent) {
        this.body = dingtalkContent;
    }
    
    // 兼容性方法：获取邮件内容，实际上返回的是body
    public String getEmailContent() {
        return this.body;
    }
    
    // 兼容性方法：获取标题，实际上返回的是subject
    public String getTitle() {
        return this.subject;
    }
}