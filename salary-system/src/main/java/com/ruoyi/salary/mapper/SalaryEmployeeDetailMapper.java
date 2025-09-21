package com.ruoyi.salary.mapper;

import java.util.List;
import com.ruoyi.salary.domain.SalaryEmployeeDetail;

/**
 * 员工薪酬明细Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryEmployeeDetailMapper 
{
    /**
     * 批量新增员工薪酬明细
     */
    public int batchSalaryEmployeeDetail(List<SalaryEmployeeDetail> salaryEmployeeDetailList);

    /**
     * 通过档案主表ID删除薪酬明细信息
     */
    public int deleteSalaryEmployeeDetailByFilesId(Long filesId);

    /**
     * 通过档案主表ID批量删除薪酬明细信息
     */
    public int deleteSalaryEmployeeDetailByFilesIds(Long[] filesIds);

    /**
     * 通过档案主表ID查询薪酬明细
     */
    public List<SalaryEmployeeDetail> selectSalaryEmployeeDetailByFilesId(Long filesId);
}