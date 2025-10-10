package com.ruoyi.saas.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.Date;

/**
 * SaaS性能监控统计对象 saas_performance_stats
 * 
 * @author ruoyi
 */
public class SaasPerformanceStats extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 租户ID */
    private String tenantId;

    /** 查询类型 */
    private String queryType;

    /** 执行时间(毫秒) */
    private Integer executionTime;
    
    /** 最大执行时间(毫秒) */
    private Integer maxExecutionTime;
    
    /** 最小执行时间(毫秒) */
    private Integer minExecutionTime;

    /** 记录数量 */
    private Integer recordCount;

    /** 执行时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date executedAt;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setTenantId(String tenantId)
    {
        this.tenantId = tenantId;
    }

    public String getTenantId()
    {
        return tenantId;
    }
    public void setQueryType(String queryType)
    {
        this.queryType = queryType;
    }

    public String getQueryType()
    {
        return queryType;
    }
    public void setExecutionTime(Integer executionTime)
    {
        this.executionTime = executionTime;
    }

    public Integer getExecutionTime()
    {
        return executionTime;
    }
    public void setRecordCount(Integer recordCount)
    {
        this.recordCount = recordCount;
    }

    public Integer getRecordCount()
    {
        return recordCount;
    }
    
    public Integer getMaxExecutionTime()
    {
        return maxExecutionTime;
    }
    
    public void setMaxExecutionTime(Integer maxExecutionTime)
    {
        this.maxExecutionTime = maxExecutionTime;
    }
    
    public Integer getMinExecutionTime()
    {
        return minExecutionTime;
    }
    
    public void setMinExecutionTime(Integer minExecutionTime)
    {
        this.minExecutionTime = minExecutionTime;
    }
    
    public void setExecutedAt(Date executedAt)
    {
        this.executedAt = executedAt;
    }

    public Date getExecutedAt()
    {
        return executedAt;
    }

    @Override
    public String toString() {
        return "SaasPerformanceStats{" +
                "id=" + id +
                ", tenantId='" + tenantId + '\'' +
                ", queryType='" + queryType + '\'' +
                ", executionTime=" + executionTime +
                ", recordCount=" + recordCount +
                ", executedAt=" + executedAt +
                '}';
    }
}