package com.ruoyi.salary.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import javax.validation.constraints.*;

/**
 * 薪酬项目对象 salary_item
 */
public class SalaryItem extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 项目ID */
    private Long itemId;

    /** 项目名称 */
    @Excel(name = "项目名称")
    @NotBlank(message = "项目名称不能为空")
    @Size(min = 1, max = 50, message = "项目名称长度不能超过50个字符")
    private String itemName;

    /** 项目编码 */
    @Excel(name = "项目编码")
    @NotBlank(message = "项目编码不能为空")
    @Size(min = 1, max = 30, message = "项目编码长度不能超过30个字符")
    private String itemCode;

    /** 项目类型（1固定项 2计算项） */
    @Excel(name = "项目类型", readConverterExp = "1=固定项,2=计算项")
    @NotBlank(message = "项目类型不能为空")
    private String itemType;

    /** 计算公式 */
    @Excel(name = "计算公式")
    @Size(max = 500, message = "计算公式长度不能超过500个字符")
    private String calculationFormula;

    /** 是否计入税前（0否 1是） */
    @Excel(name = "是否计入税前", readConverterExp = "0=否,1=是")
    @NotBlank(message = "是否计入税前不能为空")
    private String isTaxable;

    /** 项目性质（0收入项 1扣款项） */
    @Excel(name = "项目性质", readConverterExp = "0=收入项,1=扣款项")
    @NotBlank(message = "项目性质不能为空")
    private String isDeduction;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    @NotBlank(message = "状态不能为空")
    private String status;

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
    public void setItemType(String itemType) 
    {
        this.itemType = itemType;
    }

    public String getItemType() 
    {
        return itemType;
    }
    public void setCalculationFormula(String calculationFormula) 
    {
        this.calculationFormula = calculationFormula;
    }

    public String getCalculationFormula() 
    {
        return calculationFormula;
    }
    public void setIsTaxable(String isTaxable) 
    {
        this.isTaxable = isTaxable;
    }

    public String getIsTaxable() 
    {
        return isTaxable;
    }
    public void setIsDeduction(String isDeduction) 
    {
        this.isDeduction = isDeduction;
    }

    public String getIsDeduction() 
    {
        return isDeduction;
    }
    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("itemId", getItemId())
            .append("itemName", getItemName())
            .append("itemCode", getItemCode())
            .append("itemType", getItemType())
            .append("calculationFormula", getCalculationFormula())
            .append("isTaxable", getIsTaxable())
            .append("isDeduction", getIsDeduction())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}