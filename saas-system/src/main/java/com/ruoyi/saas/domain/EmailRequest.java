package com.ruoyi.saas.domain;

import javax.validation.constraints.NotBlank;

/**
 * 邮箱验证码请求DTO
 * 用于接收发送邮箱验证码的请求参数
 * 
 * @author ruoyi
 */
public class EmailRequest {
    
    /**
     * 邮箱地址
     */
    @NotBlank(message = "邮箱地址不能为空")
    private String email;
    
    // getter and setter methods
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}