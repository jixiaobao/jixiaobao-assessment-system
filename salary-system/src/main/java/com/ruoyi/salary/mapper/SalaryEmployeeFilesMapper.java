package com.ruoyi.salary.mapper;

import java.util.List;
import com.ruoyi.salary.domain.SalaryEmployeeFiles;

/**
 * 员工薪酬档案Mapper接口
 * 
 * @author ruoyi
 */
public interface SalaryEmployeeFilesMapper 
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
     * 新增员工薪酬档案
     */
    public int insertSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles);

    /**
     * 修改员工薪酬档案
     */
    public int updateSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles);

    /**
     * 删除员工薪酬档案
     */
    public int deleteSalaryEmployeeFilesById(Long id);

    /**
     * 批量删除员工薪酬档案
     */
    public int deleteSalaryEmployeeFilesByIds(Long[] ids);

    /**
     * 作废旧方案（将状态更新为0，并设置失效日期）
     */
    public int expireOldPlan(SalaryEmployeeFiles oldPlan);

    /**
     * 查询员工的历史薪酬方案列表
     */
    public List<SalaryEmployeeFiles> selectHistoryPlansByEmpId(Long empId);
}