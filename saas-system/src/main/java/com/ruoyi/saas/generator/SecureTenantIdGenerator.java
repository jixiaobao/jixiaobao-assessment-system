package com.ruoyi.saas.generator;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;

/**
 * 安全版租户ID生成器
 * 适用于对安全性要求较高的项目
 * 使用MD5哈希算法和随机数生成安全的租户ID
 * 
 * @author ruoyi
 */
public class SecureTenantIdGenerator implements TenantIdGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();
    
    @Override
    public String generateTenantId(String companyName) {
        try {
            // 计算公司名称的MD5哈希
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(companyName.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            
            // 取前8位十六进制字符
            for (int i = 0; i < 4; i++) {
                sb.append(String.format("%02x", hashBytes[i]));
            }
            
            // 添加4位随机数
            int randomNum = RANDOM.nextInt(9000) + 1000;
            sb.append(randomNum);
            
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("生成租户ID失败", e);
        }
    }
}