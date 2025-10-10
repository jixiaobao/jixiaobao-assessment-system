package com.ruoyi.saas.service;

import java.util.Map;

/**
 * SaaS邮件服务接口
 */
public interface ISaasEmailService {
    
    /**
     * 发送验证码邮件
     * @param email 目标邮箱
     * @return 发送结果Map，包含success状态和message信息
     */
    Map<String, Object> sendVerificationEmail(String email);
    
    /**
     * 验证验证码
     * @param email 邮箱
     * @param code 验证码
     * @return 验证结果Map，包含success状态和message信息
     */
    Map<String, Object> verifyCode(String email, String code);
}