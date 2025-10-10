package com.ruoyi.saas.service;

import java.util.Map;

/**
 * 告警服务接口
 * 用于发送各种系统告警通知
 * 
 * @author ruoyi
 */
public interface AlertService {
    
    /**
     * 发送告警通知
     * @param title 告警标题
     * @param message 告警消息内容
     */
    void sendAlert(String title, String message);
    
    /**
     * 发送告警通知（带参数）
     * @param title 告警标题
     * @param message 告警消息内容
     * @param params 附加参数
     */
    void sendAlert(String title, String message, Map<String, Object> params);
    
    /**
     * 发送租户注册失败告警
     * @param tenantId 租户ID
     * @param cause 失败原因
     */
    void sendRegistrationFailureAlert(String tenantId, String cause);
    
    /**
     * 发送租户注册清理失败告警
     * @param tenantId 租户ID
     * @param exception 异常信息
     */
    void sendCleanupFailureAlert(String tenantId, Exception exception);
    
    /**
     * 发送管理员通知
     * @param message 通知消息
     */
    void sendAdminNotification(String message);
}