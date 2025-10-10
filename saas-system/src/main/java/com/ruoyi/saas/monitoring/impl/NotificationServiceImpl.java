package com.ruoyi.saas.monitoring.impl;

import com.ruoyi.saas.monitoring.NotificationService;
import com.ruoyi.saas.monitoring.model.Alert;
import com.ruoyi.saas.monitoring.model.NotificationContent;
import com.ruoyi.saas.monitoring.model.NotificationRecipient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 通知发送服务实现类
 * 实现多种通知渠道的发送逻辑
 * 
 * @author ruoyi
 */
@Service
public class NotificationServiceImpl implements NotificationService {
    
    private static final Logger logger = LoggerFactory.getLogger(NotificationServiceImpl.class);
    
    // 通知发送记录，用于频率限制
    private final Map<String, Long> notificationSentRecords = new ConcurrentHashMap<>();
    
    // 频率限制配置（毫秒）
    private final Map<String, Long> rateLimitConfig = new HashMap<String, Long>() {
        {
            put("email", 60000L);     // 邮件1分钟限制一次
            put("sms", 120000L);      // 短信2分钟限制一次
            put("wechat", 60000L);    // 微信1分钟限制一次
            put("dingtalk", 60000L);   // 钉钉1分钟限制一次
        }
    };
    
    // 告警级别与通知渠道映射
    private final Map<Alert.AlertSeverity, List<String>> severityChannels = new HashMap<Alert.AlertSeverity, List<String>>() {
        {
            List<String> infoChannels = new ArrayList<>();
            infoChannels.add("email");
            put(Alert.AlertSeverity.INFO, infoChannels);
            
            List<String> warningChannels = new ArrayList<>();
            warningChannels.add("email");
            warningChannels.add("wechat");
            put(Alert.AlertSeverity.WARNING, warningChannels);
            
            List<String> errorChannels = new ArrayList<>();
            errorChannels.add("email");
            errorChannels.add("wechat");
            errorChannels.add("sms");
            put(Alert.AlertSeverity.ERROR, errorChannels);
            
            List<String> criticalChannels = new ArrayList<>();
            criticalChannels.add("email");
            criticalChannels.add("wechat");
            criticalChannels.add("sms");
            criticalChannels.add("dingtalk");
            put(Alert.AlertSeverity.CRITICAL, criticalChannels);
            
            // 为FATAL级别添加通知渠道配置（使用与CRITICAL相同的渠道）
            List<String> fatalChannels = new ArrayList<>(criticalChannels);
            put(Alert.AlertSeverity.FATAL, fatalChannels);
        }
    };
    
    @Override
    public boolean sendNotification(Alert alert) {
        try {
            // 获取通知接收人
            List<NotificationRecipient> recipients = getRecipientsByTenant(alert.getTenantId());
            if (recipients.isEmpty()) {
                logger.warn("租户 {} 没有配置通知接收人", alert.getTenantId());
                return false;
            }
            
            // 构建通知内容
            NotificationContent content = buildNotificationContent(alert);
            
            // 根据告警严重程度选择通知渠道
            List<String> defaultChannels = new ArrayList<>();
            defaultChannels.add("email");
            List<String> channels = severityChannels.getOrDefault(alert.getSeverity(), defaultChannels);
            
            boolean anySuccess = false;
            
            for (NotificationRecipient recipient : recipients) {
                for (String channel : channels) {
                    if (checkRateLimit(alert.getTenantId(), channel)) {
                        boolean success = sendByChannel(recipient, content, channel, alert);
                        if (success) {
                            anySuccess = true;
                            // 设置频率限制
                            setRateLimit(alert.getTenantId(), channel);
                        }
                    }
                }
            }
            
            return anySuccess;
        } catch (Exception e) {
            logger.error("发送通知失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public int sendNotifications(List<Alert> alerts) {
        int successCount = 0;
        
        for (Alert alert : alerts) {
            if (sendNotification(alert)) {
                successCount++;
            }
        }
        
        return successCount;
    }
    
    @Override
    public int sendCustomNotification(List<NotificationRecipient> recipients, NotificationContent content) {
        int successCount = 0;
        
        for (NotificationRecipient recipient : recipients) {
            String channel = recipient.getChannel().name().toLowerCase();
            try {
                boolean success = sendByChannel(recipient, content, channel, null);
                if (success) {
                    successCount++;
                }
            } catch (Exception e) {
                logger.error("发送自定义通知失败: {}", e.getMessage(), e);
            }
        }
        
        return successCount;
    }
    
    @Override
    public boolean sendEmail(NotificationRecipient recipient, String subject, String content) {
        try {
            // 这里应该集成实际的邮件发送服务
            logger.info("发送邮件通知到 {}: 主题={}", recipient.getContactInfo(), subject);
            // 模拟邮件发送
            return true;
        } catch (Exception e) {
            logger.error("发送邮件失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean sendSms(NotificationRecipient recipient, String content) {
        try {
            // 这里应该集成实际的短信发送服务
            logger.info("发送短信通知到 {}: {}", recipient.getContactInfo(), content);
            // 模拟短信发送
            return true;
        } catch (Exception e) {
            logger.error("发送短信失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean sendWechat(NotificationRecipient recipient, NotificationContent content) {
        try {
            // 这里应该集成实际的微信通知服务
            logger.info("发送微信通知到用户 {}: {}", recipient.getName(), content.getTitle());
            // 模拟微信发送
            return true;
        } catch (Exception e) {
            logger.error("发送微信通知失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public boolean sendDingTalk(NotificationRecipient recipient, NotificationContent content) {
        try {
            // 这里应该集成实际的钉钉通知服务
            logger.info("发送钉钉通知到用户 {}: {}", recipient.getName(), content.getTitle());
            // 模拟钉钉发送
            return true;
        } catch (Exception e) {
            logger.error("发送钉钉通知失败: {}", e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public List<NotificationRecipient> getRecipientsByTenant(String tenantId) {
        // 实际项目中应该从数据库获取配置的接收人
        // 这里模拟返回默认接收人
        List<NotificationRecipient> recipients = new ArrayList<>();
        
        // 添加默认的系统管理员
        NotificationRecipient admin = new NotificationRecipient();
        admin.setId("admin-001");
        admin.setName("系统管理员");
        admin.setContactInfo("admin@example.com");
        admin.setChannel(NotificationRecipient.NotificationChannel.EMAIL);
        admin.setTenantId(tenantId);
        recipients.add(admin);
        
        return recipients;
    }
    
    @Override
    public boolean checkRateLimit(String tenantId, String alertType) {
        String key = tenantId + ":" + alertType;
        Long lastSentTime = notificationSentRecords.get(key);
        
        if (lastSentTime == null) {
            return true;
        }
        
        Long rateLimit = rateLimitConfig.getOrDefault(alertType, 60000L);
        return System.currentTimeMillis() - lastSentTime > rateLimit;
    }
    
    @Override
    public void setRateLimit(String tenantId, String alertType) {
        String key = tenantId + ":" + alertType;
        notificationSentRecords.put(key, System.currentTimeMillis());
    }
    
    // 格式化时间的辅助方法
    private String formatTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dateTime.format(formatter);
    }
    
    @Override
    public NotificationContent buildNotificationContent(Alert alert) {
        NotificationContent content = new NotificationContent();
        
        // 根据严重程度设置标题前缀
        String severityPrefix = "";
        switch (alert.getSeverity()) {
            case INFO:
                severityPrefix = "[信息]";
                break;
            case WARNING:
                severityPrefix = "[警告]";
                break;
            case ERROR:
                severityPrefix = "[错误]";
                break;
            case CRITICAL:
                severityPrefix = "[严重]";
                break;
            case FATAL:
                severityPrefix = "[致命]";
                break;
        }
        
        // 设置通知标题
        String title = String.format("%s 租户 %s 监控告警: %s", 
            severityPrefix, alert.getTenantId(), alert.getMessage());
        content.setTitle(title);
        
        // 设置邮件内容
        StringBuilder emailBody = new StringBuilder();
        emailBody.append("<html><body>")
                .append("<h2>监控告警通知</h2>")
                .append("<table border='1' cellpadding='5' cellspacing='0'>")
                .append("<tr><td>告警ID</td><td>")
                .append(alert.getId())
                .append("</td></tr>")
                .append("<tr><td>租户ID</td><td>")
                .append(alert.getTenantId())
                .append("</td></tr>")
                .append("<tr><td>告警类型</td><td>")
                .append(alert.getType())
                .append("</td></tr>")
                .append("<tr><td>告警信息</td><td>")
                .append(alert.getMessage())
                .append("</td></tr>")
                .append("<tr><td>严重程度</td><td>")
                .append(alert.getSeverity())
                .append("</td></tr>")
                .append("<tr><td>创建时间</td><td>")
                .append(formatTime(alert.getCreateTime()))
                .append("</td></tr>")
                .append("<tr><td>发生次数</td><td>")
                .append(alert.getOccurrenceCount())
                .append("</td></tr>")
                .append("</table>")
                .append("<p>请及时处理此告警。</p>")
                .append("</body></html>");
        content.setEmailContent(emailBody.toString());
        
        // 设置短信内容（限制长度）
        String smsContent = String.format("%s %s，告警类型：%s，发生时间：%s，请及时处理。",
            severityPrefix, alert.getMessage(), alert.getType(), formatTime(alert.getCreateTime()));
        
        // 短信内容限制在70字以内
        if (smsContent.length() > 70) {
            smsContent = smsContent.substring(0, 67) + "...";
        }
        content.setSmsContent(smsContent);
        
        // 设置微信和钉钉内容
        String wechatContent = String.format("# %s\n\n" +
                "**告警ID:** %s\n" +
                "**租户ID:** %s\n" +
                "**告警类型:** %s\n" +
                "**告警信息:** %s\n" +
                "**严重程度:** %s\n" +
                "**创建时间:** %s\n" +
                "**发生次数:** %d",
            severityPrefix, alert.getId(), alert.getTenantId(), alert.getType(),
            alert.getMessage(), alert.getSeverity(), formatTime(alert.getCreateTime()),
            alert.getOccurrenceCount());
        content.setWechatContent(wechatContent);
        content.setDingtalkContent(wechatContent);
        
        return content;
    }
    
    @Override
    public void logNotification(String tenantId, String alertId, NotificationRecipient recipient, 
                               String channel, boolean success, String message) {
        logger.info("通知日志 - 租户: {}, 告警: {}, 接收人: {}, 渠道: {}, 状态: {}, 消息: {}",
            tenantId, alertId, recipient.getName(), channel, success ? "成功" : "失败", message);
        
        // 实际项目中应该将通知日志保存到数据库
    }
    
    /**
     * 根据渠道发送通知
     */
    private boolean sendByChannel(NotificationRecipient recipient, NotificationContent content, 
                                String channel, Alert alert) {
        boolean success = false;
        String message = "";
        
        try {
            switch (channel.toLowerCase()) {
                case "email":
                    success = sendEmail(recipient, content.getTitle(), content.getEmailContent());
                    message = "邮件发送" + (success ? "成功" : "失败");
                    break;
                case "sms":
                    success = sendSms(recipient, content.getSmsContent());
                    message = "短信发送" + (success ? "成功" : "失败");
                    break;
                case "wechat":
                    success = sendWechat(recipient, content);
                    message = "微信通知" + (success ? "成功" : "失败");
                    break;
                case "dingtalk":
                    success = sendDingTalk(recipient, content);
                    message = "钉钉通知" + (success ? "成功" : "失败");
                    break;
                default:
                    logger.warn("不支持的通知渠道: {}", channel);
                    return false;
            }
        } catch (Exception e) {
            logger.error("通过渠道 {} 发送通知失败: {}", channel, e.getMessage(), e);
            success = false;
            message = "发送异常: " + e.getMessage();
        }
        
        // 记录通知日志
        if (alert != null) {
            logNotification(alert.getTenantId(), alert.getId(), recipient, channel, success, message);
        }
        
        return success;
    }
}