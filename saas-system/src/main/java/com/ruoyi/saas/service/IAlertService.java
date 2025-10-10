package com.ruoyi.saas.service;

/**
 * 告警服务接口
 * 处理登录异常告警
 */
public interface IAlertService {

    /**
     * 发送登录异常告警
     * @param tenantId 租户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     */
    void sendLoginAnomalyAlert(String tenantId, String username, String clientIp);

    /**
     * 发送账号锁定告警
     * @param tenantId 租户ID
     * @param username 用户名
     */
    void sendAccountLockedAlert(String tenantId, String username);

    /**
     * 发送IP拒绝告警
     * @param tenantId 租户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     */
    void sendIpDeniedAlert(String tenantId, String username, String clientIp);
    
    /**
     * 发送系统恢复告警
     * 在系统崩溃恢复后发送通知
     */
    void sendSystemRecoveryAlert();
    
    /**
     * 发送系统恢复错误告警
     * 在系统恢复过程中发生错误时发送通知
     * @param errorMessage 错误信息
     */
    void sendSystemRecoveryErrorAlert(String errorMessage);
}