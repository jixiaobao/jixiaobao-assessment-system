package com.ruoyi.saas.security.service;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.utils.RedisUtils;
import com.ruoyi.saas.utils.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * SaaS令牌服务
 * 独立实现，支持租户标识
 */
@Component
public class SaaSTokenService {

    @Autowired
    private RedisUtils redisUtils;

    /**
     * 创建租户令牌
     * @param tenantId 租户ID
     * @param username 用户名
     * @return 令牌
     */
    public String createToken(String tenantId, String username) {
        // 保存当前租户ID
        TenantContextHolder.setTenantId(tenantId);
        
        // 生成令牌
        String token = generateToken(tenantId, username);
        
        return token;
    }

    /**
     * 生成令牌
     * @param tenantId 租户ID
     * @param username 用户名
     * @return 令牌
     */
    public String generateToken(String tenantId, String username) {
        // 生成令牌
        String token = "saas:" + tenantId + ":" + username + ":" + IdUtils.fastUUID();
        
        // 将令牌保存到Redis
        redisUtils.set(token, username, 24 * 60 * 60);
        
        return token;
    }

    /**
     * 从令牌中获取租户ID
     * @param token 令牌
     * @return 租户ID
     */
    public String getTenantIdFromToken(String token) {
        if (token != null && token.contains(":")) {
            String[] parts = token.split(":");
            if (parts.length >= 3) {
                return parts[1];
            }
        }
        return null;
    }

    /**
     * 刷新令牌
     * @param token 令牌
     */
    public void refreshToken(String token) {
        if (token != null) {
            // 刷新令牌过期时间
            redisUtils.expire(token, 24 * 60 * 60);
        }
    }

    /**
     * 删除令牌
     * @param token 令牌
     */
    public void deleteToken(String token) {
        if (token != null) {
            redisUtils.delete(token);
        }
    }

    /**
     * 验证令牌
     * @param token 令牌
     * @return 是否有效
     */
    public boolean validateToken(String token) {
        if (token != null) {
            return redisUtils.hasKey(token);
        }
        return false;
    }
}