package com.ruoyi.saas.monitoring;

import com.ruoyi.saas.monitoring.model.Alert;
import com.ruoyi.saas.monitoring.model.NotificationContent;
import com.ruoyi.saas.monitoring.model.NotificationRecipient;

import java.util.List;

/**
 * 通知发送服务接口
 * 负责将告警信息通过不同渠道发送给用户
 * 
 * @author ruoyi
 */
public interface NotificationService {
    
    /**
     * 根据告警发送通知
     * 
     * @param alert 告警对象
     * @return 是否发送成功
     */
    boolean sendNotification(Alert alert);
    
    /**
     * 批量发送通知
     * 
     * @param alerts 告警列表
     * @return 发送成功的数量
     */
    int sendNotifications(List<Alert> alerts);
    
    /**
     * 发送自定义内容的通知给指定接收人
     * 
     * @param recipients 接收人列表
     * @param content 通知内容
     * @return 发送成功的数量
     */
    int sendCustomNotification(List<NotificationRecipient> recipients, NotificationContent content);
    
    /**
     * 发送邮件通知
     * 
     * @param recipient 接收人
     * @param subject 邮件主题
     * @param content 邮件内容
     * @return 是否发送成功
     */
    boolean sendEmail(NotificationRecipient recipient, String subject, String content);
    
    /**
     * 发送短信通知
     * 
     * @param recipient 接收人
     * @param content 短信内容
     * @return 是否发送成功
     */
    boolean sendSms(NotificationRecipient recipient, String content);
    
    /**
     * 发送微信通知
     * 
     * @param recipient 接收人
     * @param content 微信通知内容
     * @return 是否发送成功
     */
    boolean sendWechat(NotificationRecipient recipient, NotificationContent content);
    
    /**
     * 发送钉钉通知
     * 
     * @param recipient 接收人
     * @param content 钉钉通知内容
     * @return 是否发送成功
     */
    boolean sendDingTalk(NotificationRecipient recipient, NotificationContent content);
    
    /**
     * 根据租户ID获取通知接收人列表
     * 
     * @param tenantId 租户ID
     * @return 通知接收人列表
     */
    List<NotificationRecipient> getRecipientsByTenant(String tenantId);
    
    /**
     * 检查通知发送频率限制
     * 
     * @param tenantId 租户ID
     * @param alertType 告警类型
     * @return 是否允许发送（true表示允许）
     */
    boolean checkRateLimit(String tenantId, String alertType);
    
    /**
     * 设置通知发送频率限制
     * 
     * @param tenantId 租户ID
     * @param alertType 告警类型
     */
    void setRateLimit(String tenantId, String alertType);
    
    /**
     * 构建告警通知内容
     * 
     * @param alert 告警对象
     * @return 通知内容
     */
    NotificationContent buildNotificationContent(Alert alert);
    
    /**
     * 记录通知发送日志
     * 
     * @param tenantId 租户ID
     * @param alertId 告警ID
     * @param recipient 接收人
     * @param channel 通知渠道
     * @param success 是否成功
     * @param message 日志消息
     */
    void logNotification(String tenantId, String alertId, NotificationRecipient recipient, 
                        String channel, boolean success, String message);
}