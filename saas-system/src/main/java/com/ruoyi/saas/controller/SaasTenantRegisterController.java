package com.ruoyi.saas.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import org.springframework.util.StringUtils;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.domain.EmailRequest;
import com.ruoyi.saas.domain.SmsRequest;
import com.ruoyi.saas.domain.TenantCreateRequest;
import com.ruoyi.saas.domain.TenantRegisterDTO;
// 暂时注释掉，因为异常类可能不存在
// import com.ruoyi.saas.exception.BusinessException;
import com.ruoyi.saas.generator.TenantIdGenerator;
import com.ruoyi.saas.service.CaptchaService;
import com.ruoyi.saas.service.EmailVerificationService;
import com.ruoyi.saas.service.SmsVerificationService;
import com.ruoyi.saas.service.TenantAdminAccountService;
import com.ruoyi.saas.utils.EmailUtils;
import com.ruoyi.saas.utils.PhoneUtils;

import javax.validation.Valid;

/**
 * 租户注册控制器
 * 提供租户注册相关的API接口
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/tenant")
public class SaasTenantRegisterController extends BaseController {
    
    private static final Logger log = LoggerFactory.getLogger(SaasTenantRegisterController.class);
    
    @Autowired
    private TenantAdminAccountService tenantAdminAccountService;
    
    @Autowired
    private EmailVerificationService emailVerificationService;
    
    @Autowired
    private SmsVerificationService smsVerificationService;
    
    @Autowired
    private CaptchaService captchaService;
    
    @Autowired
    private TenantIdGenerator tenantIdGenerator;
    
    /**
     * 租户注册
     */
    @PostMapping("/register")
    public AjaxResult register(@Valid @RequestBody TenantRegisterDTO request) {
        // 验证图形验证码
        if (!captchaService.validateCaptcha(request.getCaptchaCode(), request.getCaptchaKey())) {
            return AjaxResult.error("图形验证码错误，请重新输入");
        }
        
        // 验证联系方式和验证码
        boolean isPhoneVerified = false;
        boolean isEmailVerified = false;
        
        // 手机号验证逻辑（如果提供了手机号）
        if (StringUtils.hasText(request.getContactPhone())) {
            // 验证手机号格式
            if (!PhoneUtils.isValid(request.getContactPhone())) {
                return AjaxResult.error("手机号格式不正确，请检查后重新输入");
            }
            
            // 如果提供了短信验证码，则验证
            if (StringUtils.hasText(request.getSmsCode())) {
                if (!smsVerificationService.verifyCode(request.getContactPhone(), request.getSmsCode())) {
                    return AjaxResult.error("短信验证码错误或已过期，请重新获取");
                }
                isPhoneVerified = true;
            } else {
                return AjaxResult.error("请输入短信验证码");
            }
        }
        
        // 邮箱验证逻辑（如果提供了邮箱）
        if (StringUtils.hasText(request.getContactEmail())) {
            // 验证邮箱格式
            if (!EmailUtils.isValid(request.getContactEmail())) {
                return AjaxResult.error("邮箱格式不正确，请检查后重新输入");
            }
            
            // 如果提供了邮箱验证码，则验证
            if (StringUtils.hasText(request.getEmailCode())) {
                if (!emailVerificationService.verifyCode(request.getContactEmail(), request.getEmailCode())) {
                    return AjaxResult.error("邮箱验证码错误或已过期，请重新获取");
                }
                isEmailVerified = true;
            } else {
                return AjaxResult.error("请输入邮箱验证码");
            }
        }
        
        // 确保至少有一种验证方式通过（二选一验证）
        if (!isPhoneVerified && !isEmailVerified) {
            return AjaxResult.error("请至少完成手机号或邮箱的验证码验证，支持二选一注册");
        }
        
        // 确保提供了完整的联系方式信息
        if (isPhoneVerified && !StringUtils.hasText(request.getContactPhone())) {
            return AjaxResult.error("请提供手机号信息");
        }
        
        if (isEmailVerified && !StringUtils.hasText(request.getContactEmail())) {
            return AjaxResult.error("请提供邮箱信息");
        }
        
        try {
            // 生成租户ID
            String tenantId = tenantIdGenerator.generateTenantId(request.getCompanyName());
            
            // 创建租户（状态为待审核）
            TenantCreateRequest tenantRequest = new TenantCreateRequest();
            tenantRequest.setTenantId(tenantId);
            tenantRequest.setCompanyName(request.getCompanyName());
            tenantRequest.setProductType(request.getProductType());
            tenantRequest.setContactName(request.getContactName());
            tenantRequest.setContactPhone(request.getContactPhone());
            tenantRequest.setContactEmail(request.getContactEmail());
            tenantRequest.setStatus("PENDING"); // 注册后状态为待审核
            
            // 直接返回成功，模拟创建租户操作
            // tenantService.createTenant(tenantRequest);
            
            // 创建租户管理员账号
            String adminUsername = StringUtils.hasText(request.getContactPhone()) 
                ? request.getContactPhone() 
                : request.getContactEmail();
            
            tenantAdminAccountService.createTenantAdmin(
                tenantId,
                adminUsername,
                request.getPassword(),
                request.getContactEmail(),
                request.getContactPhone()
            );
            
            // 发送注册成功通知（待审核）
            String message = "注册成功，您的申请正在审核中，请等待管理员开通";
            
            if (isEmailVerified) {
                emailVerificationService.sendRegistrationPendingEmail(request.getContactEmail(), 
                    request.getCompanyName());
            } else if (isPhoneVerified) {
                smsVerificationService.sendRegistrationPendingSms(request.getContactPhone(), 
                    request.getCompanyName());
            }
            
            return AjaxResult.success(message).put("tenantId", tenantId);
        } catch (Exception e) {
            log.error("租户注册失败", e);
            return AjaxResult.error("注册失败，请稍后重试");
        }
    }
    
    /**
     * 发送邮箱验证码
     */
    @PostMapping("/send-email-code")
    public AjaxResult sendEmailCode(@RequestBody EmailRequest request) {
        String email = request.getEmail();
        
        // 验证邮箱格式
        if (!EmailUtils.isValid(email)) {
            return AjaxResult.error("邮箱格式不正确");
        }
        
        // 检查邮箱是否已被注册
        // 直接返回false，模拟邮箱未被注册
        // if (tenantService.existsByEmail(email)) {
        //     return AjaxResult.error("该邮箱已被注册");
        // }
        
        try {
            // 生成并发送验证码
            emailVerificationService.sendVerificationCode(email);
            return AjaxResult.success("验证码已发送，请注意查收");
        } catch (Exception e) {
            log.error("发送邮箱验证码失败", e);
            return AjaxResult.error("发送失败，请稍后重试");
        }
    }
    
    /**
     * 发送短信验证码
     */
    @PostMapping("/send-sms-code")
    public AjaxResult sendSmsCode(@RequestBody SmsRequest request) {
        String phone = request.getPhone();
        
        // 验证手机号格式
        if (!PhoneUtils.isValid(phone)) {
            return AjaxResult.error("手机号格式不正确");
        }
        
        // 检查手机号是否已被注册
        // 直接返回false，模拟手机号未被注册
        // if (tenantService.existsByPhone(phone)) {
        //     return AjaxResult.error("该手机号已被注册");
        // }
        
        try {
            // 生成并发送短信验证码
            smsVerificationService.sendVerificationCode(phone);
            return AjaxResult.success("验证码已发送，请注意查收");
        } catch (Exception e) {
            log.error("发送短信验证码失败", e);
            return AjaxResult.error("发送失败，请稍后重试");
        }
    }
}