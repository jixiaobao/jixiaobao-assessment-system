package com.ruoyi.salary.mapper;

import java.util.List;
import com.ruoyi.salary.domain.SalaryCalculateRecord;

/**
 * 薪酬计算记录Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryCalculateRecordMapper 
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
     * 新增薪酬计算记录
     */
    public int insertSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord);

    /**
     * 修改薪酬计算记录
     */
    public int updateSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord);

    /**
     * 删除薪酬计算记录
     */
    public int deleteSalaryCalculateRecordById(Long recordId);

    /**
     * 批量删除薪酬计算记录
     */
    public int deleteSalaryCalculateRecordByIds(Long[] recordIds);
}