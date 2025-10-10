package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.domain.EmailRequest;
import com.ruoyi.saas.service.IEmailService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

/**
 * 邮箱服务测试类
 * 用于测试邮箱验证码发送和验证功能
 * 
 * @author ruoyi
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class EmailServiceTest {
    
    @Autowired
    private IEmailService emailService;
    
    /**
     * 测试发送邮箱验证码
     * 注意：在实际测试前，请确保已正确配置邮件服务器信息
     */
    @Test
    public void testSendVerificationCode() {
        try {
            EmailRequest emailRequest = new EmailRequest();
            // 请替换为实际的测试邮箱地址
            emailRequest.setEmail("test@example.com");
            
            System.out.println("开始发送验证码邮件...");
            emailService.sendVerificationCode(emailRequest);
            System.out.println("验证码邮件发送完成");
        } catch (Exception e) {
            System.err.println("发送验证码邮件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 测试发送指定验证码的邮件
     * 用于验证与SaaSVerificationCodeService的集成
     */
    @Test
    public void testSendVerificationEmail() {
        try {
            String email = "test@example.com"; // 请替换为实际的测试邮箱地址
            String code = "123456"; // 测试用的验证码
            
            System.out.println("开始发送指定验证码邮件...");
            emailService.sendVerificationEmail(email, code);
            System.out.println("指定验证码邮件发送完成");
        } catch (Exception e) {
            System.err.println("发送指定验证码邮件失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}