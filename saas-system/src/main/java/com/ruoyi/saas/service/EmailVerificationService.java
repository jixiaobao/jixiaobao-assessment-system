package com.ruoyi.saas.service;

/**
 * 邮箱验证服务接口
 * 提供邮箱验证码发送和验证功能
 * 
 * @author ruoyi
 */
public interface EmailVerificationService {
    
    /**
     * 发送验证码到邮箱
     * @param email 邮箱地址
     */
    void sendVerificationCode(String email);
    
    /**
     * 发送验证码到邮箱（带图形验证码校验）
     * @param email 邮箱地址
     * @param uuid 图形验证码标识
     * @param captcha 图形验证码
     */
    void sendVerificationCode(String email, String uuid, String captcha);
    
    /**
     * 验证邮箱验证码
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifyCode(String email, String code);
    
    /**
     * 发送注册待审核邮件
     * @param email 邮箱地址
     * @param companyName 公司名称
     */
    void sendRegistrationPendingEmail(String email, String companyName);
}