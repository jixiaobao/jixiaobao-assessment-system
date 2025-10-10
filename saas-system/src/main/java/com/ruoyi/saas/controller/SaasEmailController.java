package com.ruoyi.saas.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.service.ISaasEmailService;

/**
 * SaaS邮件控制器
 * 处理邮件验证码相关请求
 */
@RestController
@RequestMapping("/saas/email")
public class SaasEmailController {

    @Autowired
    private ISaasEmailService saasEmailService;
    
    /**
     * 发送验证码邮件
     * @param email 目标邮箱
     * @return 结果
     */
    @PostMapping("/send-code")
    @Anonymous  // 添加匿名访问注解，允许未登录用户访问
    public AjaxResult sendVerificationCode(@RequestParam("email") String email) {
        try {
            // 验证邮箱格式 - 确保格式正确
            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                return AjaxResult.error("无效的邮箱地址格式");
            }
            
            Map<String, Object> result = saasEmailService.sendVerificationEmail(email);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success(result.get("message"));
            } else {
                return AjaxResult.error(result.get("message").toString());
            }
        } catch (Exception e) {
            return AjaxResult.error("发送验证码失败：" + e.getMessage());
        }
    }
    
    /**
     * 验证验证码
     * @param email 邮箱
     * @param code 验证码
     * @return 结果
     */
    @PostMapping("/verify-code")
    @Anonymous  // 添加匿名访问注解，允许未登录用户访问
    public AjaxResult verifyCode(@RequestParam("email") String email, 
                                @RequestParam("code") String code) {
        try {
            Map<String, Object> result = saasEmailService.verifyCode(email, code);
            if ((Boolean) result.get("success")) {
                return AjaxResult.success(result.get("message"));
            } else {
                return AjaxResult.error(result.get("message").toString());
            }
        } catch (Exception e) {
            return AjaxResult.error("验证码验证失败：" + e.getMessage());
        }
    }
}