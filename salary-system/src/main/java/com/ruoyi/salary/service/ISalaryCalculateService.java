package com.ruoyi.salary.service;

import java.util.List;
import com.ruoyi.salary.domain.SalaryCalculateRecord;
import com.ruoyi.salary.domain.SalaryCalculateDetail;

/**
 * 薪酬计算Service接口
 * 
 * @author ruoyi
 */
public interface ISalaryCalculateService 
{
    /**
     * 查询薪酬计算记录
     */
    public SalaryCalculateRecord selectSalaryCalculateRecordById(Long recordId);

    /**
     * 根据账期查询薪酬计算记录
     */
    public SalaryCalculateRecord selectSalaryCalculateRecordByPeriod(String period);

    /**
     * 查询薪酬计算记录列表
     */
    public List<SalaryCalculateRecord> selectSalaryCalculateRecordList(SalaryCalculateRecord salaryCalculateRecord);

    /**
     * 查询薪酬计算明细列表
     */
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailList(SalaryCalculateDetail salaryCalculateDetail);

    /**
     * 根据记录ID查询明细列表
     */
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailByRecordId(Long recordId);

    /**
     * 执行月度薪酬核算
     * 核心功能：根据选定账期，计算所有员工的薪酬
     */
    public int calculateMonthlySalary(String period);

    /**
     * 审核薪酬计算结果
     */
    public int auditSalaryCalculateRecord(Long recordId);

    /**
     * 确认发放薪酬
     */
    public int confirmSalaryPayment(Long recordId);

    /**
     * 新增薪酬计算记录
     */
    public int insertSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord);

    /**
     * 修改薪酬计算记录
     */
    public int updateSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord);

    /**
     * 批量删除薪酬计算记录
     */
    public int deleteSalaryCalculateRecordByIds(Long[] recordIds);

    /**
     * 删除薪酬计算记录信息
     */
    public int deleteSalaryCalculateRecordById(Long recordId);
}