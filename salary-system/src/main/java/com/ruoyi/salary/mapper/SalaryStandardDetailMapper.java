package com.ruoyi.salary.mapper;

import java.util.List;
import com.ruoyi.salary.domain.SalaryStandardDetail;

/**
 * 薪酬标准明细Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryStandardDetailMapper
{
    /**
     * 批量新增薪酬标准明细
     * 
     * @param salaryStandardDetailList 薪酬标准明细列表
     * @return 结果
     */
    public int batchSalaryStandardDetail(List<SalaryStandardDetail> salaryStandardDetailList);

    /**
     * 通过标准ID删除薪酬标准明细
     * 
     * @param standardId 标准ID
     * @return 结果
     */
    public int deleteSalaryStandardDetailByStandardId(Long standardId);

    /**
     * 通过标准ID批量删除薪酬标准明细
     * 
     * @param standardIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSalaryStandardDetailByStandardIds(Long[] standardIds);

    /**
     * 查询薪酬标准明细列表
     * 
     * @param standardId 标准ID
     * @return 薪酬标准明细集合
     */
    public List<SalaryStandardDetail> selectSalaryStandardDetailByStandardId(Long standardId);
}