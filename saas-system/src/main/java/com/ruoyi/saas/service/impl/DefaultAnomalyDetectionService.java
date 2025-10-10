package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.service.IAnomalyDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 登录异常检测服务
 * 检测异常登录行为
 */
@Service
public class DefaultAnomalyDetectionService implements IAnomalyDetectionService {

    private static final Logger log = LoggerFactory.getLogger(DefaultAnomalyDetectionService.class);

    // 登录IP记录缓存
    private final ConcurrentHashMap<String, String> recentLoginIps = new ConcurrentHashMap<>();
    
    // 短时间内不同IP登录计数
    private final ConcurrentHashMap<String, AtomicInteger> ipChangeCount = new ConcurrentHashMap<>();

    /**
     * 检测登录异常
     * @param tenantId 租户ID
     * @param username 用户名
     * @param clientIp 客户端IP
     * @return 是否检测到异常
     */
    public boolean detectLoginAnomaly(String tenantId, String username, String clientIp) {
        if (tenantId == null || username == null || clientIp == null) {
            return false;
        }

        String key = tenantId + ":" + username;
        String previousIp = recentLoginIps.get(key);

        // 检查IP变更异常
        boolean ipChangeAnomaly = false;
        if (previousIp != null && !previousIp.equals(clientIp)) {
            // 同一个用户短时间内从不同IP登录
            AtomicInteger count = ipChangeCount.computeIfAbsent(key, k -> new AtomicInteger(0));
            int changeCount = count.incrementAndGet();
            
            // 2次以上不同IP登录视为异常
            ipChangeAnomaly = changeCount >= 2;
            
            if (ipChangeAnomaly) {
                log.warn("检测到IP变更异常，租户ID: {}, 用户名: {}, 前IP: {}, 当前IP: {}", 
                        tenantId, username, previousIp, clientIp);
            }
        } else {
            // IP相同，重置计数
            ipChangeCount.remove(key);
        }

        // 更新最近登录IP
        recentLoginIps.put(key, clientIp);

        // 检测其他异常模式（可以根据需要扩展）
        boolean otherAnomaly = false;

        return ipChangeAnomaly || otherAnomaly;
    }

    /**
     * 重置异常检测状态（登录成功后调用）
     * @param tenantId 租户ID
     * @param username 用户名
     */
    public void resetAnomalyDetection(String tenantId, String username) {
        if (tenantId == null || username == null) {
            return;
        }

        String key = tenantId + ":" + username;
        ipChangeCount.remove(key);
        // 保留recentLoginIps用于下次检测
        log.debug("重置异常检测状态，租户ID: {}, 用户名: {}", tenantId, username);
    }
}