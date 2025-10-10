package com.ruoyi.saas.domain;

import java.util.Date;

/**
 * 租户创建请求
 * 用于内部服务创建租户时的参数传递
 * 
 * @author ruoyi
 */
public class TenantCreateRequest {
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 公司名称
     */
    private String companyName;
    
    /**
     * 产品类型
     */
    private String productType;
    
    /**
     * 联系人姓名
     */
    private String contactName;
    
    /**
     * 联系手机号
     */
    private String contactPhone;
    
    /**
     * 联系邮箱
     */
    private String contactEmail;
    
    /**
     * 租户状态
     */
    private String status;
    
    /**
     * 过期时间
     */
    private Date expireTime;
    
    // getter and setter methods
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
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
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getExpireTime() {
        return expireTime;
    }
    
    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }
}