package com.ruoyi.saas.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.domain.EmailRequest;

/**
 * 邮箱服务接口
 * 
 * @author ruoyi
 */
public interface IEmailService {
    
    /**
     * 发送邮箱验证码
     * 
     * @param emailRequest 邮箱请求参数
     * @return 发送结果
     */
    AjaxResult sendVerificationCode(EmailRequest emailRequest);
    
    /**
     * 发送指定验证码的邮件
     * 用于与SaaSVerificationCodeService集成
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @throws Exception 发送异常
     */
    void sendVerificationEmail(String email, String code) throws Exception;
    
    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @return 验证结果
     */
    AjaxResult verifyCode(String email, String code);
}