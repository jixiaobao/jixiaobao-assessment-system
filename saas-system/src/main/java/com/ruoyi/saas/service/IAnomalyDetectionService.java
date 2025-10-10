package com.ruoyi.saas.service;

/**
 * 异常登录检测服务接口
 * 检测异常登录行为
 */
public interface IAnomalyDetectionService {

    /**
     * 检测登录异常
     * @param tenantId 租户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     * @return 是否检测到异常
     */
    boolean detectLoginAnomaly(String tenantId, String username, String clientIp);

    /**
     * 重置异常检测状态（登录成功后调用）
     * @param tenantId 租户ID
     * @param username 用户名
     */
    void resetAnomalyDetection(String tenantId, String username);
}