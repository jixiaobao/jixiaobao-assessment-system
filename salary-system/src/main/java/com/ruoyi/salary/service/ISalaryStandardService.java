package com.ruoyi.salary.service;

import java.util.List;
import com.ruoyi.salary.domain.SalaryStandard;

/**
 * 薪酬标准信息Service接口
 * 
 * @author ruoyi
 */
public interface ISalaryStandardService
{
    /**
     * 查询薪酬标准信息
     * 
     * @param standardId 薪酬标准信息主键
     * @return 薪酬标准信息
     */
    public SalaryStandard selectSalaryStandardById(Long standardId);

    /**
     * 查询薪酬标准信息列表
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 薪酬标准信息集合
     */
    public List<SalaryStandard> selectSalaryStandardList(SalaryStandard salaryStandard);

    /**
     * 新增薪酬标准信息
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果
     */
    public int insertSalaryStandard(SalaryStandard salaryStandard);

    /**
     * 修改薪酬标准信息
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果
     */
    public int updateSalaryStandard(SalaryStandard salaryStandard);

    /**
     * 批量删除薪酬标准信息
     * 
     * @param standardIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSalaryStandardByIds(Long[] standardIds);

    /**
     * 删除薪酬标准信息信息
     * 
     * @param standardId 薪酬标准信息主键
     * @return 结果
     */
    public int deleteSalaryStandardById(Long standardId);

    /**
     * 校验标准名称是否唯一
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果
     */
    public boolean checkStandardNameUnique(SalaryStandard salaryStandard);
}