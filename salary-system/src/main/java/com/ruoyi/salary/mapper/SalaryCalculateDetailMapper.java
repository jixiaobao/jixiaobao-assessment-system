package com.ruoyi.salary.mapper;

import java.util.List;
import com.ruoyi.salary.domain.SalaryCalculateDetail;

/**
 * 薪酬计算明细Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryCalculateDetailMapper 
{
    /**
     * 查询薪酬计算明细
     */
    public SalaryCalculateDetail selectSalaryCalculateDetailById(Long detailId);

    /**
     * 查询薪酬计算明细列表
     */
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailList(SalaryCalculateDetail salaryCalculateDetail);

    /**
     * 通过记录ID查询明细列表
     */
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailByRecordId(Long recordId);

    /**
     * 新增薪酬计算明细
     */
    public int insertSalaryCalculateDetail(SalaryCalculateDetail salaryCalculateDetail);

    /**
     * 批量新增薪酬计算明细
     */
    public int batchInsertSalaryCalculateDetail(List<SalaryCalculateDetail> detailList);

    /**
     * 修改薪酬计算明细
     */
    public int updateSalaryCalculateDetail(SalaryCalculateDetail salaryCalculateDetail);

    /**
     * 删除薪酬计算明细
     */
    public int deleteSalaryCalculateDetailById(Long detailId);

    /**
     * 批量删除薪酬计算明细
     */
    public int deleteSalaryCalculateDetailByIds(Long[] detailIds);
    
    /**
     * 根据记录ID删除薪酬计算明细
     */
    public int deleteSalaryCalculateDetailByRecordId(Long recordId);
}