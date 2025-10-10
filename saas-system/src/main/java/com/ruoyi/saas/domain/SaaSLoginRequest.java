package com.ruoyi.saas.domain;

import lombok.Data;

/**
 * SaaS登录请求对象
 * 用于处理手机号和邮箱验证码登录
 */
@Data
public class SaaSLoginRequest {
    
    /**
     * 用户名/手机号/邮箱
     */
    private String username;
    
    /**
     * 图形验证码
     */
    private String captcha;
    
    /**
     * 图形验证码标识
     */
    private String uuid;
    
    /**
     * 短信/邮箱验证码
     */
    private String smsCode;
    
    /**
     * 是否邮箱登录
     */
    private boolean isEmail;
    
    /**
     * 记住密码
     */
    private boolean rememberMe;
    
    /**
     * 登录类型：account(账号密码), phone(手机号验证码), email(邮箱验证码)
     */
    private String loginType;
}