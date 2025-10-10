package com.ruoyi.saas.utils;

import java.util.UUID;
import java.util.Random;

/**
 * ID生成工具类
 * 提供UUID生成、随机数生成等功能
 */
public class IdUtils {

    /**
     * 生成UUID，使用性能更好的方式
     * @return UUID字符串
     */
    public static String fastUUID() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成标准UUID
     * @return UUID字符串
     */
    public static String genUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * 生成指定长度的随机数字字符串
     * @param length 长度
     * @return 随机数字字符串
     */
    public static String randomNumbers(int length) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    /**
     * 生成指定长度的随机字符串（包含大小写字母和数字）
     * @param length 长度
     * @return 随机字符串
     */
    public static String randomString(int length) {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成验证码字符串
     * @param length 验证码长度
     * @return 验证码字符串
     */
    public static String generateVerifyCode(int length) {
        return randomNumbers(length);
    }
}