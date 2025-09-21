package com.ruoyi.salary.service;

import java.util.List;
import com.ruoyi.salary.domain.SalaryEmployeeFiles;

/**
 * 员工薪酬档案Service接口
 * 
 * @author ruoyi
 */
public interface ISalaryEmployeeFilesService 
{
    /**
     * 查询员工薪酬档案
     */
    public SalaryEmployeeFiles selectSalaryEmployeeFilesById(Long id);

    /**
     * 查询员工薪酬档案列表
     */
    public List<SalaryEmployeeFiles> selectSalaryEmployeeFilesList(SalaryEmployeeFiles salaryEmployeeFiles);

    /**
     * 查询员工当前生效的薪酬方案
     */
    public SalaryEmployeeFiles selectCurrentActivePlanByEmpId(Long empId);

    /**
     * 新增员工薪酬档案（包含历史版本管理逻辑）
     */
    public int insertSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles);

    /**
     * 修改员工薪酬档案
     */
    public int updateSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles);

    /**
     * 批量删除员工薪酬档案
     */
    public int deleteSalaryEmployeeFilesByIds(Long[] ids);

    /**
     * 删除员工薪酬档案信息
     */
    public int deleteSalaryEmployeeFilesById(Long id);

    /**
     * 查询员工的历史薪酬方案列表
     */
    public List<SalaryEmployeeFiles> selectHistoryPlansByEmpId(Long empId);
}