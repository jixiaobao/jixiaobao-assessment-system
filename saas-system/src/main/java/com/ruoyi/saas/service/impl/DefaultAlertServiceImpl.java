package com.ruoyi.saas.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ruoyi.saas.service.AlertService;

import java.util.Map;

/**
 * 默认告警服务实现
 * 提供系统告警通知功能
 * 
 * @author ruoyi
 */
@Service
public class DefaultAlertServiceImpl implements AlertService {
    
    private static final Logger log = LoggerFactory.getLogger(DefaultAlertServiceImpl.class);
    
    /**
     * 发送告警通知
     */
    @Override
    public void sendAlert(String title, String message) {
        log.error("[告警] {}: {}", title, message);
        // 实际项目中这里应该集成邮件、短信、消息队列等告警机制
        // 例如：emailService.sendAlertEmail(title, message);
        // 或：smsService.sendAlertSms(adminPhone, title + ": " + message);
    }
    
    /**
     * 发送告警通知（带参数）
     */
    @Override
    public void sendAlert(String title, String message, Map<String, Object> params) {
        StringBuilder paramString = new StringBuilder();
        if (params != null && !params.isEmpty()) {
            paramString.append("，参数：");
            params.forEach((key, value) -> {
                paramString.append(key).append("=").append(value).append(", ");
            });
            // 移除最后一个逗号和空格
            if (paramString.length() > 5) {
                paramString.setLength(paramString.length() - 2);
            }
        }
        log.error("[告警] {}: {}{}", title, message, paramString.toString());
        
        // 实际项目中这里应该集成更完善的告警系统
        // 例如：messageQueueService.send("alert-topic", new AlertMessage(title, message, params));
    }
    
    /**
     * 发送租户注册失败告警
     */
    @Override
    public void sendRegistrationFailureAlert(String tenantId, String cause) {
        String message = "租户注册失败，租户ID: " + tenantId + "，失败原因: " + cause;
        log.error("[租户注册告警] {}", message);
        
        // 实际项目中这里应该发送通知给管理员
        // 例如：adminNotificationService.send("租户注册失败", message);
    }
    
    /**
     * 发送租户注册清理失败告警
     */
    @Override
    public void sendCleanupFailureAlert(String tenantId, Exception exception) {
        String message = "租户注册数据清理失败，租户ID: " + tenantId + "，错误信息: " + exception.getMessage();
        log.error("[租户清理告警] {}", message, exception);
        
        // 实际项目中这里应该发送紧急通知给管理员
        // 例如：emergencyAlertService.send("租户数据清理失败", message);
    }
    
    /**
     * 发送管理员通知
     */
    @Override
    public void sendAdminNotification(String message) {
        log.warn("[管理员通知] {}", message);
        
        // 实际项目中这里应该发送通知给所有系统管理员
        // 例如：notificationService.sendToAdmins("系统通知", message);
    }
}