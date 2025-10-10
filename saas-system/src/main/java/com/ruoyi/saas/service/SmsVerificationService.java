package com.ruoyi.saas.service;

/**
 * 短信验证服务接口
 * 提供短信验证码发送和验证功能
 * 
 * @author ruoyi
 */
public interface SmsVerificationService {
    
    /**
     * 发送短信验证码
     * @param phone 手机号码
     */
    void sendVerificationCode(String phone);
    
    /**
     * 发送短信验证码（带图形验证码校验）
     * @param phone 手机号码
     * @param uuid 图形验证码标识
     * @param captcha 图形验证码
     */
    void sendVerificationCode(String phone, String uuid, String captcha);
    
    /**
     * 验证短信验证码
     * @param phone 手机号码
     * @param code 验证码
     * @return 是否验证成功
     */
    boolean verifyCode(String phone, String code);
    
    /**
     * 发送注册待审核短信
     * @param phone 手机号码
     * @param companyName 公司名称
     */
    void sendRegistrationPendingSms(String phone, String companyName);
}