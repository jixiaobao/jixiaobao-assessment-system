package com.ruoyi.saas.utils;

import java.util.regex.Pattern;

/**
 * 手机号工具类
 * 用于手机号格式验证等操作
 * 
 * @author ruoyi
 */
public class PhoneUtils {
    
    /**
     * 中国手机号正则表达式
     * 支持最新的手机号段
     */
    private static final Pattern CHINESE_PHONE_PATTERN = Pattern.compile(
        "^1[3-9]\\d{9}$");
    
    /**
     * 验证手机号格式是否正确
     * @param phone 手机号
     * @return 是否为有效手机号
     */
    public static boolean isValid(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return CHINESE_PHONE_PATTERN.matcher(phone.trim()).matches();
    }
}