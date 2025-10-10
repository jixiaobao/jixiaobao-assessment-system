package com.ruoyi.saas.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

/**
 * 租户资源配额实体类
 */
@Data
@TableName("saas_tenant_quota")
public class TenantQuota {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String tenantId;
    private Integer cpuQuota;      // CPU使用率上限百分比
    private Integer memoryQuota;   // 内存使用上限(MB)
    private Integer storageQuota;  // 存储空间上限(MB)
    private Integer dailyApiQuota; // 每日API调用限额
    private Integer concurrentUserQuota; // 并发用户数限额
    private Integer dataRecordsQuota;    // 数据记录数限额
    private Integer attachmentQuota;     // 附件总大小限额(MB)
    private Boolean isEnabled = true;    // 该租户的配额控制是否启用
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
    
    // 显式添加getter和setter方法，确保编译通过
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTenantId() {
        return tenantId;
    }
    
    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
    
    public Integer getCpuQuota() {
        return cpuQuota;
    }
    
    public void setCpuQuota(Integer cpuQuota) {
        this.cpuQuota = cpuQuota;
    }
    
    public Integer getMemoryQuota() {
        return memoryQuota;
    }
    
    public void setMemoryQuota(Integer memoryQuota) {
        this.memoryQuota = memoryQuota;
    }
    
    public Integer getStorageQuota() {
        return storageQuota;
    }
    
    public void setStorageQuota(Integer storageQuota) {
        this.storageQuota = storageQuota;
    }
    
    public Integer getDailyApiQuota() {
        return dailyApiQuota;
    }
    
    public void setDailyApiQuota(Integer dailyApiQuota) {
        this.dailyApiQuota = dailyApiQuota;
    }
    
    public Integer getConcurrentUserQuota() {
        return concurrentUserQuota;
    }
    
    public void setConcurrentUserQuota(Integer concurrentUserQuota) {
        this.concurrentUserQuota = concurrentUserQuota;
    }
    
    public Integer getDataRecordsQuota() {
        return dataRecordsQuota;
    }
    
    public void setDataRecordsQuota(Integer dataRecordsQuota) {
        this.dataRecordsQuota = dataRecordsQuota;
    }
    
    public Integer getAttachmentQuota() {
        return attachmentQuota;
    }
    
    public void setAttachmentQuota(Integer attachmentQuota) {
        this.attachmentQuota = attachmentQuota;
    }
    
    public Boolean getIsEnabled() {
        return isEnabled;
    }
    
    public void setIsEnabled(Boolean isEnabled) {
        this.isEnabled = isEnabled;
    }
    
    public Date getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
    
    public Date getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}