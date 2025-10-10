package com.ruoyi.saas.domain;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 租户注册请求DTO
 * 用于接收租户注册时的请求参数
 * 
 * @author ruoyi
 */
public class TenantRegisterDTO {
    
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    @Size(max = 100, message = "公司名称长度不能超过100个字符")
    private String companyName;
    
    /**
     * 产品类型
     */
    @Size(max = 50, message = "产品类型长度不能超过50个字符")
    private String productType;
    
    /**
     * 联系人姓名
     */
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
    private String contactName;
    
    /**
     * 联系手机号
     */
    @Size(max = 20, message = "手机号长度不能超过20个字符")
    private String contactPhone;
    
    /**
     * 联系邮箱
     */
    @Size(max = 100, message = "邮箱长度不能超过100个字符")
    private String contactEmail;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    /**
     * 图形验证码
     */
    @NotBlank(message = "图形验证码不能为空")
    private String captchaCode;
    
    /**
     * 图形验证码key
     */
    @NotBlank(message = "图形验证码key不能为空")
    private String captchaKey;
    
    /**
     * 短信验证码
     */
    private String smsCode;
    
    /**
     * 邮箱验证码
     */
    private String emailCode;
    
    // getter and setter methods
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getProductType() {
        return productType;
    }
    
    public void setProductType(String productType) {
        this.productType = productType;
    }
    
    public String getContactName() {
        return contactName;
    }
    
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getCaptchaCode() {
        return captchaCode;
    }
    
    public void setCaptchaCode(String captchaCode) {
        this.captchaCode = captchaCode;
    }
    
    public String getCaptchaKey() {
        return captchaKey;
    }
    
    public void setCaptchaKey(String captchaKey) {
        this.captchaKey = captchaKey;
    }
    
    public String getSmsCode() {
        return smsCode;
    }
    
    public void setSmsCode(String smsCode) {
        this.smsCode = smsCode;
    }
    
    public String getEmailCode() {
        return emailCode;
    }
    
    public void setEmailCode(String emailCode) {
        this.emailCode = emailCode;
    }
}