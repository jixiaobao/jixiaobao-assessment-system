package com.ruoyi.saas.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.regex.PatternSyntaxException;

/**
 * SaaS注册请求DTO
 * 用于封装用户注册请求参数，支持手机号注册和邮箱注册
 * 
 * @author ruoyi
 */
@Data
public class SaaSRegisterDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 注册类型：phone-手机号注册，email-邮箱注册
     */
    @NotBlank(message = "注册类型不能为空")
    private String registerType;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 5, max = 20, message = "用户名长度必须在5-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_-]{5,20}$", message = "用户名格式不正确")
    private String username;

    /**
     * 手机号（手机号注册时使用）
     */
    private String phone;

    /**
     * 邮箱（邮箱注册时使用）
     */
    private String email;

    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_-]{6,20}$", message = "密码格式不正确")
    private String password;

    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;

    /**
     * 验证码（手机/邮箱验证码）
     */
    @NotBlank(message = "验证码不能为空")
    private String code;

    /**
     * 图形验证码唯一标识
     */
    private String uuid;

    /**
     * 图形验证码
     */
    private String captcha;

    /**
     * 租户ID
     */
    private String tenantId = "master";

    /**
     * 验证注册信息是否有效
     * 
     * @return 是否有效
     */
    public boolean isValid() {
        // 验证登录类型
        if (!"phone".equals(registerType) && !"email".equals(registerType)) {
            return false;
        }

        // 根据注册类型验证联系方式
        if ("phone".equals(registerType)) {
            if (!isValidPhone(phone)) {
                return false;
            }
        } else if ("email".equals(registerType)) {
            if (!isValidEmail(email)) {
                return false;
            }
        }

        // 验证密码一致性
        if (!password.equals(confirmPassword)) {
            return false;
        }

        return true;
    }

    /**
     * 验证手机号格式
     * 
     * @param phone 手机号
     * @return 是否有效
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.isEmpty()) {
            return false;
        }
        try {
            // 中国大陆手机号正则
            return java.util.regex.Pattern.matches("^1[3-9]\\d{9}$", phone);
        } catch (PatternSyntaxException e) {
            return false;
        }
    }

    /**
     * 验证邮箱格式
     * 
     * @param email 邮箱
     * @return 是否有效
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }
        try {
            // 简单的邮箱正则验证
            return java.util.regex.Pattern.matches("^[\\w.-]+@[\\w.-]+\\.[\\w]+$", email);
        } catch (PatternSyntaxException e) {
            return false;
        }
    }
}