package com.ruoyi.saas.domain.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 邮箱注册DTO
 * 用于封装邮箱注册请求参数
 * 
 * @author ruoyi
 */
public class SaaSEmailRegisterDTO {
    
    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 20, message = "用户名长度必须在3-20个字符之间")
    private String username;
    
    /**
     * 邮箱地址
     */
    @NotBlank(message = "邮箱地址不能为空")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    /**
     * 确认密码
     */
    @NotBlank(message = "确认密码不能为空")
    private String confirmPassword;
    
    /**
     * 邮箱验证码
     */
    @NotBlank(message = "邮箱验证码不能为空")
    private String emailCode;
    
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
     * 租户ID
     */
    private Long tenantId;
    
    /**
     * 检查密码和确认密码是否一致
     * @return 是否一致
     */
    public boolean isPasswordMatch() {
        return password != null && password.equals(confirmPassword);
    }
    
    /**
     * 验证DTO是否有效
     * @return 是否有效
     */
    public boolean isValid() {
        return username != null && email != null && password != null && 
               confirmPassword != null && emailCode != null && captchaUuid != null && 
               captchaCode != null && isPasswordMatch();
    }
    
    // getter and setter
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    
    public String getEmailCode() {
        return emailCode;
    }
    
    public void setEmailCode(String emailCode) {
        this.emailCode = emailCode;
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
    
    public Long getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
}