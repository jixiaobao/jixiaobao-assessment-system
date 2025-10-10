package com.ruoyi.saas.domain;

import javax.validation.constraints.NotBlank;

/**
 * 短信验证码请求DTO
 * 用于接收发送短信验证码的请求参数
 * 
 * @author ruoyi
 */
public class SmsRequest {
    
    /**
     * 手机号码
     */
    @NotBlank(message = "手机号码不能为空")
    private String phone;
    
    // getter and setter methods
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
}