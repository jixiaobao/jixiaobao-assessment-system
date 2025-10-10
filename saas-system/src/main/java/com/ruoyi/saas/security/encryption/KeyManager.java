package com.ruoyi.saas.security.encryption;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * 密钥管理器
 * 负责为每个租户生成和管理独立的加密密钥
 * 支持密钥定期轮换，无需停机
 */
@Component
public class KeyManager {
    private static final String KEY_PREFIX = "tenant:encryption:key:";
    private static final String ACTIVE_KEY_SUFFIX = ":active";
    private static final String PREVIOUS_KEY_SUFFIX = ":previous";
    private static final int KEY_EXPIRY_DAYS = 30; // 密钥有效期30天
    private static final int ROTATION_GRACE_PERIOD_DAYS = 7; // 密钥轮换宽限期7天
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    /**
     * 获取租户的加密密钥
     * @param tenantId 租户ID
     * @return 租户的加密密钥
     */
    public SecretKey getKeyForTenant(String tenantId) {
        String activeKey = getActiveKey(tenantId);
        if (activeKey != null) {
            return decodeKey(activeKey);
        }
        
        // 如果没有密钥，创建新密钥
        return generateAndStoreKey(tenantId);
    }
    
    /**
     * 轮换指定租户的密钥
     * @param tenantId 租户ID
     */
    public void rotateKey(String tenantId) {
        String activeKeyKey = KEY_PREFIX + tenantId + ACTIVE_KEY_SUFFIX;
        String previousKeyKey = KEY_PREFIX + tenantId + PREVIOUS_KEY_SUFFIX;
        
        // 将当前活跃密钥移到前一个密钥位置
        String currentActiveKey = redisTemplate.opsForValue().get(activeKeyKey);
        if (currentActiveKey != null) {
            redisTemplate.opsForValue().set(previousKeyKey, currentActiveKey);
            redisTemplate.expire(previousKeyKey, ROTATION_GRACE_PERIOD_DAYS, TimeUnit.DAYS);
        }
        
        // 生成新的活跃密钥
        SecretKey newKey = generateKey();
        String encodedKey = encodeKey(newKey);
        redisTemplate.opsForValue().set(activeKeyKey, encodedKey);
        redisTemplate.expire(activeKeyKey, KEY_EXPIRY_DAYS, TimeUnit.DAYS);
    }
    
    /**
     * 批量轮换所有租户的密钥
     */
    public void rotateAllKeys() {
        // 这里应该实现批量轮换逻辑，通常由定时任务调用
        // 为了简单起见，这里只是示例
    }
    
    private String getActiveKey(String tenantId) {
        return redisTemplate.opsForValue().get(KEY_PREFIX + tenantId + ACTIVE_KEY_SUFFIX);
    }
    
    private SecretKey generateAndStoreKey(String tenantId) {
        SecretKey key = generateKey();
        String encodedKey = encodeKey(key);
        String keyKey = KEY_PREFIX + tenantId + ACTIVE_KEY_SUFFIX;
        
        redisTemplate.opsForValue().set(keyKey, encodedKey);
        redisTemplate.expire(keyKey, KEY_EXPIRY_DAYS, TimeUnit.DAYS);
        
        return key;
    }
    
    private SecretKey generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(256); // 使用256位AES密钥
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("无法生成加密密钥", e);
        }
    }
    
    private String encodeKey(SecretKey key) {
        return Base64.getEncoder().encodeToString(key.getEncoded());
    }
    
    private SecretKey decodeKey(String encodedKey) {
        byte[] keyBytes = Base64.getDecoder().decode(encodedKey);
        return new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");
    }
}