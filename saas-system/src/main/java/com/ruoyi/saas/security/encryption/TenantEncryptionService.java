package com.ruoyi.saas.security.encryption;

import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.exception.EncryptionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 租户加密服务
 * 实现租户级别独立加密密钥管理机制
 */
@Component
public class TenantEncryptionService {
    @Autowired
    private KeyManager keyManager;
    // TenantContextHolder提供的是静态方法，不需要注入实例
    
    // 获取租户专属加密密钥
    private SecretKey getTenantEncryptionKey() {
        String tenantId = TenantContextHolder.getCurrentTenantId();
        return keyManager.getKeyForTenant(tenantId);
    }
    
    // 加密敏感数据
    public String encryptSensitiveData(String plainText) {
        SecretKey key = getTenantEncryptionKey();
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            
            byte[] encryptedData = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            ByteBuffer byteBuffer = ByteBuffer.allocate(iv.length + encryptedData.length);
            byteBuffer.put(iv);
            byteBuffer.put(encryptedData);
            
            return Base64.getEncoder().encodeToString(byteBuffer.array());
        } catch (Exception e) {
            throw new EncryptionException("加密失败", e);
        }
    }
    
    // 解密敏感数据
    public String decryptSensitiveData(String encryptedText) {
        SecretKey key = getTenantEncryptionKey();
        try {
            byte[] encryptedData = Base64.getDecoder().decode(encryptedText);
            ByteBuffer byteBuffer = ByteBuffer.wrap(encryptedData);
            
            byte[] iv = new byte[12];
            byteBuffer.get(iv);
            
            byte[] cipherText = new byte[byteBuffer.remaining()];
            byteBuffer.get(cipherText);
            
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            GCMParameterSpec spec = new GCMParameterSpec(128, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            
            byte[] decryptedData = cipher.doFinal(cipherText);
            return new String(decryptedData, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new EncryptionException("解密失败", e);
        }
    }
}