package com.ruoyi.saas.domain;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 租户注册请求类
 * 用于接收租户注册的请求参数
 * 
 * @author ruoyi
 */
public class TenantRegisterRequest {
    
    /**
     * 公司名称
     */
    @NotBlank(message = "公司名称不能为空")
    @Size(max = 200, message = "公司名称长度不能超过200个字符")
    private String companyName;
    
    /**
     * 联系人姓名
     */
    @NotBlank(message = "联系人姓名不能为空")
    @Size(max = 50, message = "联系人姓名长度不能超过50个字符")
    private String contactName;
    
    /**
     * 联系邮箱
     */
    @NotBlank(message = "联系邮箱不能为空")
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    private String contactEmail;
    
    /**
     * 联系电话
     */
    @NotBlank(message = "联系电话不能为空")
    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    private String contactPhone;
    
    /**
     * 密码
     */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 20, message = "密码长度必须在6-20个字符之间")
    private String password;
    
    /**
     * 产品类型
     */
    @Size(max = 50, message = "产品类型长度不能超过50个字符")
    private String productType;
    
    /**
     * 行业类型
     */
    @Size(max = 50, message = "行业类型长度不能超过50个字符")
    private String industryType;
    
    // Getters and Setters
    
    public String getCompanyName() {
        return companyName;
    }
    
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    
    public String getContactName() {
        return contactName;
    }
    
    public void setContactName(String contactName) {
        this.contactName = contactName;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }
    
    public String getContactPhone() {
        return contactPhone;
    }
    
    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getProductType() {
        return productType;
    }
    
    public void setProductType(String productType) {
        this.productType = productType;
    }
    
    public String getIndustryType() {
        return industryType;
    }
    
    public void setIndustryType(String industryType) {
        this.industryType = industryType;
    }
    
    @Override
    public String toString() {
        return "TenantRegisterRequest{" +
                "companyName='" + companyName + '\'' +
                ", contactName='" + contactName + '\'' +
                ", contactEmail='" + contactEmail + '\'' +
                ", contactPhone='" + contactPhone + '\'' +
                ", productType='" + productType + '\'' +
                ", industryType='" + industryType + '\'' +
                '}';
    }
}