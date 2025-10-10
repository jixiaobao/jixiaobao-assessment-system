package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.dto.SaaSRegisterDTO;

/**
 * SaaS注册服务接口
 * 定义租户用户注册相关的业务方法
 * 
 * @author ruoyi
 */
public interface ISaaSRegisterService {

    /**
     * 发送短信验证码
     * 
     * @param phone 手机号
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     */
    void sendSmsVerificationCode(String phone, String uuid, String captcha);

    /**
     * 发送邮箱验证码
     * 
     * @param email 邮箱地址
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     */
    void sendEmailVerificationCode(String email, String uuid, String captcha);

    /**
     * 用户注册
     * 
     * @param registerDTO 注册信息
     * @return 是否注册成功
     */
    boolean register(SaaSRegisterDTO registerDTO);

    /**
     * 验证短信验证码
     * 
     * @param phone 手机号
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifySmsCode(String phone, String code);

    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @return 是否验证通过
     */
    boolean verifyEmailCode(String email, String code);

    /**
     * 检查用户名是否已存在
     * 
     * @param username 用户名
     * @return 是否存在
     */
    boolean checkUsernameExists(String username);

    /**
     * 检查手机号是否已被注册
     * 
     * @param phone 手机号
     * @return 是否存在
     */
    boolean checkPhoneExists(String phone);

    /**
     * 检查邮箱是否已被注册
     * 
     * @param email 邮箱地址
     * @return 是否存在
     */
    boolean checkEmailExists(String email);
}