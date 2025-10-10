package com.ruoyi.saas.utils;

import java.util.regex.Pattern;

/**
 * 邮箱工具类
 * 用于邮箱格式验证等操作
 * 
 * @author ruoyi
 */
public class EmailUtils {
    
    /**
     * 邮箱正则表达式
     * 符合RFC标准的邮箱格式验证
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    
    /**
     * 验证邮箱格式是否正确
     * @param email 邮箱地址
     * @return 是否为有效邮箱
     */
    public static boolean isValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
}