package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.saas.domain.EmailRequest;
import com.ruoyi.saas.service.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 邮箱验证控制器
 * 提供发送验证码和验证验证码的API接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/email")
public class EmailController extends BaseController {
    
    @Autowired
    private IEmailService emailService;
    
    /**
     * 发送邮箱验证码
     * 
     * @param emailRequest 邮箱请求参数
     * @return 发送结果
     */
    @Log(title = "发送邮箱验证码", businessType = BusinessType.OTHER)
    @PostMapping("/sendCode")
    public AjaxResult sendVerificationCode(@Valid @RequestBody EmailRequest emailRequest) {
        return emailService.sendVerificationCode(emailRequest);
    }
    
    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code 验证码
     * @return 验证结果
     */
    @Log(title = "验证邮箱验证码", businessType = BusinessType.OTHER)
    @GetMapping("/verifyCode")
    public AjaxResult verifyCode(@RequestParam String email, @RequestParam String code) {
        return emailService.verifyCode(email, code);
    }
}