package com.ruoyi.salary.domain;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 薪酬计算记录对象 salary_calculate_record
 * 
 * @author ruoyi
 */
public class SalaryCalculateRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 计算账期 */
    private String period;

    /** 计算时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date calculateDate;

    /** 核算总人数 */
    private Integer totalEmpCount;

    /** 应发总金额 */
    private BigDecimal totalAmount;

    /** 状态（0计算中 1计算完成 2已审核 3已发放） */
    private String status;

    /** 薪酬计算明细列表 */
    private List<SalaryCalculateDetail> detailList;

    public void setRecordId(Long recordId)
    {
        this.recordId = recordId;
    }

    public Long getRecordId()
    {
        return recordId;
    }
    public void setPeriod(String period)
    {
        this.period = period;
    }

    public String getPeriod()
    {
        return period;
    }
    public void setCalculateDate(Date calculateDate)
    {
        this.calculateDate = calculateDate;
    }

    public Date getCalculateDate()
    {
        return calculateDate;
    }
    public void setTotalEmpCount(Integer totalEmpCount)
    {
        this.totalEmpCount = totalEmpCount;
    }

    public Integer getTotalEmpCount()
    {
        return totalEmpCount;
    }
    public void setTotalAmount(BigDecimal totalAmount)
    {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalAmount()
    {
        return totalAmount;
    }
    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }
    
    public List<SalaryCalculateDetail> getDetailList()
    {
        return detailList;
    }
    
    public void setDetailList(List<SalaryCalculateDetail> detailList)
    {
        this.detailList = detailList;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("recordId", getRecordId())
            .append("period", getPeriod())
            .append("calculateDate", getCalculateDate())
            .append("totalEmpCount", getTotalEmpCount())
            .append("totalAmount", getTotalAmount())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}