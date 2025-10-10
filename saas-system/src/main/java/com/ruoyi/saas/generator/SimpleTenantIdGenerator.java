package com.ruoyi.saas.generator;

import java.util.Random;

/**
 * 简化版租户ID生成器
 * 适用于中小项目，生成简单易识别的租户ID
 * 基于公司名称生成，保持简短且易识别
 * 
 * @author ruoyi
 */
public class SimpleTenantIdGenerator implements TenantIdGenerator {
    
    private static final Random RANDOM = new Random();
    
    @Override
    public String generateTenantId(String companyName) {
        // 处理公司名称，保留字母、数字，并处理中文
        StringBuilder baseBuilder = new StringBuilder();
        for (char c : companyName.toCharArray()) {
            if (Character.isLetterOrDigit(c)) {
                baseBuilder.append(Character.toLowerCase(c));
            }
        }
        
        // 如果处理后为空，使用默认前缀
        String base = baseBuilder.toString();
        if (base.isEmpty()) {
            base = "tenant";
        }
        
        // 限制长度，防止过长
        if (base.length() > 20) {
            base = base.substring(0, 20);
        }
        
        // 添加时间戳后4位和2位随机数作为唯一标识，确保唯一性
        long timestampSuffix = System.currentTimeMillis() % 10000;
        int randomSuffix = RANDOM.nextInt(100);
        return base + "-" + timestampSuffix + String.format("%02d", randomSuffix);
    }
}