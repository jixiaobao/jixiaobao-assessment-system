package com.ruoyi.saas.domain;

import com.ruoyi.common.annotation.Excel;
import java.util.Date;

/**
 * 租户视图对象
 * 用于超级管理员查看租户信息的数据传输对象
 */
public class TenantVO {

    /** 租户ID */
    @Excel(name = "租户ID")
    private String tenantId;

    /** 公司名称 */
    @Excel(name = "公司名称")
    private String companyName;

    /** 联系人姓名 */
    @Excel(name = "联系人")
    private String contactName;

    /** 手机号 */
    @Excel(name = "手机号")
    private String phone;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 租户状态 */
    @Excel(name = "租户状态")
    private String status;

    /** 创建时间 */
    @Excel(name = "创建时间")
    private Date createTime;

    /** 到期时间 */
    @Excel(name = "到期时间")
    private Date expireTime;

    /** 备注信息 */
    @Excel(name = "备注")
    private String remark;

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

    public String getContactName() {
        return contactName;
    }

    public void setContactName(String contactName) {
        this.contactName = contactName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(Date expireTime) {
        this.expireTime = expireTime;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}