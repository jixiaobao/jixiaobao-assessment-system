package com.ruoyi.salary.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 员工薪酬明细对象 salary_employee_detail
 * 
 * @author ruoyi
 */
public class SalaryEmployeeDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long detailId;

    /** 档案主表ID */
    private Long empFilesId;

    /** 项目ID */
    private Long itemId;

    /** 项目名称 */
    private String itemName;

    /** 项目编码 */
    private String itemCode;

    /** 项目值 (最终生效的金额) */
    private BigDecimal itemValue;

    public void setDetailId(Long detailId)
    {
        this.detailId = detailId;
    }

    public Long getDetailId()
    {
        return detailId;
    }

    public void setEmpFilesId(Long empFilesId)
    {
        this.empFilesId = empFilesId;
    }

    public Long getEmpFilesId()
    {
        return empFilesId;
    }

    public void setItemId(Long itemId)
    {
        this.itemId = itemId;
    }

    public Long getItemId()
    {
        return itemId;
    }

    public void setItemName(String itemName)
    {
        this.itemName = itemName;
    }

    public String getItemName()
    {
        return itemName;
    }

    public void setItemCode(String itemCode)
    {
        this.itemCode = itemCode;
    }

    public String getItemCode()
    {
        return itemCode;
    }

    public void setItemValue(BigDecimal itemValue)
    {
        this.itemValue = itemValue;
    }

    public BigDecimal getItemValue()
    {
        return itemValue;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("detailId", getDetailId())
            .append("empFilesId", getEmpFilesId())
            .append("itemId", getItemId())
            .append("itemName", getItemName())
            .append("itemCode", getItemCode())
            .append("itemValue", getItemValue())
            .toString();
    }
}