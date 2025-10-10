package com.ruoyi.saas.domain.dto;

import javax.validation.constraints.NotBlank;
import java.util.regex.Pattern;

/**
 * 手机号邮箱登录DTO
 * 目前主要用于邮箱登录功能
 * 
 * @author ruoyi
 */
public class SaaSPhoneEmailLoginDTO {
    
    /**
     * 登录账号（手机号或邮箱）
     */
    @NotBlank(message = "登录账号不能为空")
    private String account;
    
    /**
     * 密码（用于账号密码登录）
     */
    private String password;
    
    /**
     * 验证码（用于验证码登录）
     */
    @NotBlank(message = "验证码不能为空")
    private String code;
    
    /**
     * 验证码UUID
     */
    @NotBlank(message = "验证码UUID不能为空")
    private String uuid;
    
    /**
     * 登录类型：email（邮箱验证码登录）、account（邮箱密码登录）
     */
    @NotBlank(message = "登录类型不能为空")
    private String loginType;
    
    /**
     * 租户ID
     */
    private Long tenantId;
    
    /**
     * 判断账号是否为手机号
     * @return 是否为手机号
     */
    public boolean isPhoneNumber() {
        if (account == null) {
            return false;
        }
        // 简单的手机号正则验证（中国大陆手机号）
        return Pattern.matches("^1[3-9]\\d{9}$", account);
    }
    
    /**
     * 判断账号是否为邮箱
     * @return 是否为邮箱
     */
    public boolean isEmail() {
        if (account == null) {
            return false;
        }
        // 简单的邮箱正则验证
        return Pattern.matches("^[a-zA-Z0-9_.-]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z0-9]{2,6}$", account);
    }
    
    // getter and setter
    public String getAccount() {
        return account;
    }
    
    public void setAccount(String account) {
        this.account = account;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    public String getUuid() {
        return uuid;
    }
    
    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
    
    public String getLoginType() {
        return loginType;
    }
    
    public void setLoginType(String loginType) {
        this.loginType = loginType;
    }
    
    public Long getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(Long tenantId) {
        this.tenantId = tenantId;
    }
}