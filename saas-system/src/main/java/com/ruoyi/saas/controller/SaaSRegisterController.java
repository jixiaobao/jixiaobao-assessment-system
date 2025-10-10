package com.ruoyi.saas.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.domain.dto.SaaSRegisterDTO;
import com.ruoyi.saas.service.ISaaSRegisterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SaaS注册控制器
 * 处理租户用户的注册请求，支持手机和邮箱注册
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/register")
@Api(tags = "SaaS注册接口")
public class SaaSRegisterController {

    @Autowired
    private ISaaSRegisterService registerService;

    /**
     * 发送短信验证码（用于注册）
     * 
     * @param phone 手机号
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     * @return 发送结果
     */
    @Anonymous
    @PostMapping("/sendSmsCode")
    @ApiOperation("发送短信验证码")
    public AjaxResult sendSmsCode(String phone, String uuid, String captcha) {
        try {
            registerService.sendSmsVerificationCode(phone, uuid, captcha);
            return AjaxResult.success("短信验证码发送成功");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 发送邮箱验证码（用于注册）
     * 
     * @param email 邮箱地址
     * @param uuid 图形验证码唯一标识
     * @param captcha 图形验证码
     * @return 发送结果
     */
    @Anonymous
    @PostMapping("/sendEmailCode")
    @ApiOperation("发送邮箱验证码")
    public AjaxResult sendEmailCode(String email, String uuid, String captcha) {
        try {
            registerService.sendEmailVerificationCode(email, uuid, captcha);
            return AjaxResult.success("邮箱验证码发送成功");
        } catch (Exception e) {
            return AjaxResult.error(e.getMessage());
        }
    }

    /**
     * 用户注册
     * 支持手机号注册和邮箱注册
     * 
     * @param registerDTO 注册信息
     * @return 注册结果
     */
    @Anonymous
    @PostMapping
    @ApiOperation("用户注册")
    public AjaxResult register(@RequestBody SaaSRegisterDTO registerDTO) {
        try {
            // 验证注册信息
            if (!registerDTO.isValid()) {
                return AjaxResult.error("注册信息无效");
            }
            
            // 调用注册服务进行注册
            boolean success = registerService.register(registerDTO);
            
            if (success) {
                return AjaxResult.success("注册成功，请登录");
            } else {
                return AjaxResult.error("注册失败，请稍后重试");
            }
        } catch (Exception e) {
            return AjaxResult.error("注册失败：" + e.getMessage());
        }
    }

    /**
     * 检查用户账号是否已存在
     * 
     * @param username 用户名
     * @return 检查结果
     */
    @Anonymous
    @PostMapping("/checkUsername")
    @ApiOperation("检查用户名是否存在")
    public AjaxResult checkUsername(String username) {
        boolean exists = registerService.checkUsernameExists(username);
        return AjaxResult.success().put("exists", exists);
    }

    /**
     * 检查手机号是否已被注册
     * 
     * @param phone 手机号
     * @return 检查结果
     */
    @Anonymous
    @PostMapping("/checkPhone")
    @ApiOperation("检查手机号是否已注册")
    public AjaxResult checkPhone(String phone) {
        boolean exists = registerService.checkPhoneExists(phone);
        return AjaxResult.success().put("exists", exists);
    }

    /**
     * 检查邮箱是否已被注册
     * 
     * @param email 邮箱地址
     * @return 检查结果
     */
    @Anonymous
    @PostMapping("/checkEmail")
    @ApiOperation("检查邮箱是否已注册")
    public AjaxResult checkEmail(String email) {
        boolean exists = registerService.checkEmailExists(email);
        return AjaxResult.success().put("exists", exists);
    }
}