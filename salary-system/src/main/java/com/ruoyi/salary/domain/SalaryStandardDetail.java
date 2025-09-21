package com.ruoyi.salary.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 薪酬标准明细对象 salary_standard_detail
 * 
 * @author ruoyi
 */
public class SalaryStandardDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long detailId;

    /** 标准ID */
    private Long standardId;

    /** 项目ID */
    private Long itemId;

    /** 项目名称 */
    private String itemName;

    /** 金额 */
    private Double amount;

    /** 计算方式 */
    private String calculationMethod;

    public void setDetailId(Long detailId)
    {
        this.detailId = detailId;
    }

    public Long getDetailId()
    {
        return detailId;
    }
    public void setStandardId(Long standardId)
    {
        this.standardId = standardId;
    }

    public Long getStandardId()
    {
        return standardId;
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
    public void setAmount(Double amount)
    {
        this.amount = amount;
    }

    public Double getAmount()
    {
        return amount;
    }
    public void setCalculationMethod(String calculationMethod)
    {
        this.calculationMethod = calculationMethod;
    }

    public String getCalculationMethod()
    {
        return calculationMethod;
    }
}