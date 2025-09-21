package com.ruoyi.salary.domain;

import java.math.BigDecimal;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * 薪酬计算明细对象 salary_calculate_detail
 * 
 * @author ruoyi
 */
public class SalaryCalculateDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 明细ID */
    private Long detailId;

    /** 记录ID */
    private Long recordId;

    /** 员工ID */
    private Long empId;

    /** 员工姓名 */
    private String empName;

    /** 部门ID */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 基本工资 */
    private BigDecimal baseSalary;

    /** 岗位津贴 */
    private BigDecimal postAllowance;

    /** 绩效奖金 */
    private BigDecimal performanceBonus;

    /** 其他补贴 */
    private BigDecimal otherAllowance;

    /** 养老保险 */
    private BigDecimal pensionInsurance;

    /** 医疗保险 */
    private BigDecimal medicalInsurance;

    /** 失业保险 */
    private BigDecimal unemploymentInsurance;

    /** 住房公积金 */
    private BigDecimal housingFund;

    /** 个税 */
    private BigDecimal incomeTax;

    /** 其他扣款 */
    private BigDecimal otherDeduction;

    /** 应发合计 */
    private BigDecimal grossPay;

    /** 扣款合计 */
    private BigDecimal totalDeduction;

    /** 实发金额 */
    private BigDecimal netPay;

    /** 计算状态（0成功 1失败） */
    private String calculateStatus;

    /** 错误信息 */
    private String errorMsg;

    // getter和setter方法
    public Long getDetailId() {
        return detailId;
    }

    public void setDetailId(Long detailId) {
        this.detailId = detailId;
    }

    public Long getRecordId() {
        return recordId;
    }

    public void setRecordId(Long recordId) {
        this.recordId = recordId;
    }

    public Long getEmpId() {
        return empId;
    }

    public void setEmpId(Long empId) {
        this.empId = empId;
    }

    public String getEmpName() {
        return empName;
    }

    public void setEmpName(String empName) {
        this.empName = empName;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getDeptName() {
        return deptName;
    }

    public void setDeptName(String deptName) {
        this.deptName = deptName;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public void setBaseSalary(BigDecimal baseSalary) {
        this.baseSalary = baseSalary;
    }

    public BigDecimal getPostAllowance() {
        return postAllowance;
    }

    public void setPostAllowance(BigDecimal postAllowance) {
        this.postAllowance = postAllowance;
    }

    public BigDecimal getPerformanceBonus() {
        return performanceBonus;
    }

    public void setPerformanceBonus(BigDecimal performanceBonus) {
        this.performanceBonus = performanceBonus;
    }

    public BigDecimal getOtherAllowance() {
        return otherAllowance;
    }

    public void setOtherAllowance(BigDecimal otherAllowance) {
        this.otherAllowance = otherAllowance;
    }

    public BigDecimal getPensionInsurance() {
        return pensionInsurance;
    }

    public void setPensionInsurance(BigDecimal pensionInsurance) {
        this.pensionInsurance = pensionInsurance;
    }

    public BigDecimal getMedicalInsurance() {
        return medicalInsurance;
    }

    public void setMedicalInsurance(BigDecimal medicalInsurance) {
        this.medicalInsurance = medicalInsurance;
    }

    public BigDecimal getUnemploymentInsurance() {
        return unemploymentInsurance;
    }

    public void setUnemploymentInsurance(BigDecimal unemploymentInsurance) {
        this.unemploymentInsurance = unemploymentInsurance;
    }

    public BigDecimal getHousingFund() {
        return housingFund;
    }

    public void setHousingFund(BigDecimal housingFund) {
        this.housingFund = housingFund;
    }

    public BigDecimal getIncomeTax() {
        return incomeTax;
    }

    public void setIncomeTax(BigDecimal incomeTax) {
        this.incomeTax = incomeTax;
    }

    public BigDecimal getOtherDeduction() {
        return otherDeduction;
    }

    public void setOtherDeduction(BigDecimal otherDeduction) {
        this.otherDeduction = otherDeduction;
    }

    public BigDecimal getGrossPay() {
        return grossPay;
    }

    public void setGrossPay(BigDecimal grossPay) {
        this.grossPay = grossPay;
    }

    public BigDecimal getTotalDeduction() {
        return totalDeduction;
    }

    public void setTotalDeduction(BigDecimal totalDeduction) {
        this.totalDeduction = totalDeduction;
    }

    public BigDecimal getNetPay() {
        return netPay;
    }

    public void setNetPay(BigDecimal netPay) {
        this.netPay = netPay;
    }

    public String getCalculateStatus() {
        return calculateStatus;
    }

    public void setCalculateStatus(String calculateStatus) {
        this.calculateStatus = calculateStatus;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("detailId", getDetailId())
            .append("recordId", getRecordId())
            .append("empId", getEmpId())
            .append("empName", getEmpName())
            .append("deptId", getDeptId())
            .append("deptName", getDeptName())
            .append("baseSalary", getBaseSalary())
            .append("postAllowance", getPostAllowance())
            .append("performanceBonus", getPerformanceBonus())
            .append("otherAllowance", getOtherAllowance())
            .append("pensionInsurance", getPensionInsurance())
            .append("medicalInsurance", getMedicalInsurance())
            .append("unemploymentInsurance", getUnemploymentInsurance())
            .append("housingFund", getHousingFund())
            .append("incomeTax", getIncomeTax())
            .append("otherDeduction", getOtherDeduction())
            .append("grossPay", getGrossPay())
            .append("totalDeduction", getTotalDeduction())
            .append("netPay", getNetPay())
            .append("calculateStatus", getCalculateStatus())
            .append("errorMsg", getErrorMsg())
            .append("createTime", getCreateTime())
            .toString();
    }
}