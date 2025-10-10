package com.ruoyi.saas.domain.dto;

import javax.validation.constraints.NotBlank;

/**
 * 验证码验证请求DTO
 * 用于封装验证码验证请求参数
 * 
 * @author ruoyi
 */
public class CodeVerificationRequestDTO {
    
    /**
     * 邮箱地址/手机号
     */
    @NotBlank(message = "账号不能为空")
    private String account;
    
    /**
     * 验证码
     */
    @NotBlank(message = "验证码不能为空")
    private String code;
    
    /**
     * 验证码类型：phone（手机验证码）、email（邮箱验证码）
     */
    @NotBlank(message = "验证码类型不能为空")
    private String type;
    
    /**
     * 租户ID
     */
    private Long tenantId;
    
    // getter and setter
    public String getAccount() {
        return account;
    }
    
    public void setAccount(String account) {
        this.account = account;
    }
    
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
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