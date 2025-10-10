package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.service.ILoginAttemptService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 登录尝试服务实现
 * 使用Redis或内存存储管理登录失败次数
 */
@Service
public class LoginAttemptServiceImpl implements ILoginAttemptService {

    private static final Logger log = LoggerFactory.getLogger(LoginAttemptServiceImpl.class);

    // 默认最大登录失败次数
    private static final int DEFAULT_MAX_ATTEMPTS = 5;

    // 默认锁定时间（分钟）
    private static final int DEFAULT_LOCK_TIME = 30;

    // 内存存储登录尝试次数（在没有Redis的情况下使用）
    private final ConcurrentHashMap<String, Integer> loginAttempts = new ConcurrentHashMap<>();

    @Autowired(required = false)
    private RedisTemplate<String, Integer> redisTemplate;

    @Override
    public boolean hasExceededMaxAttempts(String tenantId, String username) {
        String key = generateKey(tenantId, username);
        Integer attempts = getAttempts(key);
        return attempts >= getMaxAttempts(tenantId);
    }

    @Override
    public void recordFailedAttempt(String tenantId, String username, String clientIp) {
        String key = generateKey(tenantId, username);
        Integer attempts = getAttempts(key);
        int newAttempts = (attempts == null) ? 1 : attempts + 1;
        
        // 存储新的尝试次数
        setAttempts(key, newAttempts);
        log.warn("记录登录失败尝试，租户ID: {}, 用户名: {}, IP: {}, 失败次数: {}", 
                tenantId, username, clientIp, newAttempts);

        // 登录失败尝试已记录到日志和存储
    }

    @Override
    public void resetAttempts(String tenantId, String username) {
        String key = generateKey(tenantId, username);
        if (redisTemplate != null) {
            redisTemplate.delete(key);
        } else {
            loginAttempts.remove(key);
        }
        log.debug("重置登录尝试次数，租户ID: {}, 用户名: {}", tenantId, username);
    }

    @Override
    public int getMaxAttempts(String tenantId) {
        // 在实际项目中，应该根据租户配置返回不同的最大尝试次数
        // 这里简单返回默认值
        return DEFAULT_MAX_ATTEMPTS;
    }

    /**
     * 生成Redis或Map的键
     */
    private String generateKey(String tenantId, String username) {
        return "login_attempt:" + tenantId + ":" + username;
    }

    /**
     * 获取登录尝试次数
     */
    private Integer getAttempts(String key) {
        if (redisTemplate != null) {
            try {
                return redisTemplate.opsForValue().get(key);
            } catch (Exception e) {
                log.warn("从Redis获取登录尝试次数失败，使用内存存储", e);
                // 降级到内存存储
                return loginAttempts.getOrDefault(key, 0);
            }
        } else {
            return loginAttempts.getOrDefault(key, 0);
        }
    }

    /**
     * 设置登录尝试次数
     */
    private void setAttempts(String key, int attempts) {
        if (redisTemplate != null) {
            try {
                redisTemplate.opsForValue().set(key, attempts, DEFAULT_LOCK_TIME, TimeUnit.MINUTES);
            } catch (Exception e) {
                log.warn("向Redis存储登录尝试次数失败，使用内存存储", e);
                // 降级到内存存储
                loginAttempts.put(key, attempts);
            }
        } else {
            loginAttempts.put(key, attempts);
        }
    }
}