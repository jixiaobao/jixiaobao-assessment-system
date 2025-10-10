package com.ruoyi.saas.domain.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * 邮箱验证码请求DTO
 * 用于封装发送邮箱验证码的请求参数
 * 
 * @author ruoyi
 */
public class EmailCodeRequestDTO {
    
    /**
     * 邮箱地址
     */
    @NotBlank(message = "邮箱地址不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 图形验证码UUID
     */
    @NotBlank(message = "图形验证码UUID不能为空")
    private String captchaUuid;
    
    /**
     * 图形验证码
     */
    @NotBlank(message = "图形验证码不能为空")
    private String captchaCode;
    
    /**
     * 验证码类型：register（注册）、login（登录）、resetPassword（重置密码）等
     */
    @NotBlank(message = "验证码类型不能为空")
    private String type;
    
    /**
     * 租户ID
     */
    private Long tenantId;
    
    // getter and setter
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getCaptchaUuid() {
        return captchaUuid;
    }
    
    public void setCaptchaUuid(String captchaUuid) {
        this.captchaUuid = captchaUuid;
    }
    
    public String getCaptchaCode() {
        return captchaCode;
    }
    
    public void setCaptchaCode(String captchaCode) {
        this.captchaCode = captchaCode;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Long getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
}