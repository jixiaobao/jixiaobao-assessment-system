package com.ruoyi.saas.domain;

import java.util.Date;

/**
 * 租户期限设置DTO
 * 用于超级管理员设置租户使用期限的数据传输对象
 */
public class TenantExpiryDTO {
    
    /**
     * 租户ID
     */
    private String tenantId;
    
    /**
     * 到期日期
     */
    private Date expiryDate;
    
    /**
     * 套餐名称
     */
    private String planName;
    
    // getter and setter methods
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public Date getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(Date expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public String getPlanName() {
        return planName;
    }
    
    public void setPlanName(String planName) {
        this.planName = planName;
    }
    
    @Override
    public String toString() {
        return "TenantExpiryDTO{" +
                "tenantId='" + tenantId + '\'' +
                ", expiryDate=" + expiryDate +
                ", planName='" + planName + '\'' +
                '}';
    }
}