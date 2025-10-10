package com.ruoyi.saas.domain.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * SaaS登录请求DTO
 * 用于封装登录请求参数，支持账号密码登录和手机号验证码登录
 * 
 * @author ruoyi
 */
@Data
public class SaaSLoginDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 登录类型：account-账号密码登录，phone-手机号验证码登录
     */
    @NotBlank(message = "登录类型不能为空")
    private String loginType;

    /**
     * 用户名/手机号/邮箱
     */
    @NotBlank(message = "用户名/手机号/邮箱不能为空")
    private String username;

    /**
     * 密码（账号登录时使用）
     */
    private String password;

    /**
     * 验证码（手机验证码登录时使用）
     */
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
    private String tenantId;

    /**
     * 记住密码
     */
    private boolean rememberMe = false;
}