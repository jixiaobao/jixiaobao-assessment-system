package com.ruoyi.salary.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.salary.domain.SalaryEmployeeFiles;
import com.ruoyi.salary.service.ISalaryEmployeeFilesService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 员工薪酬档案Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/salary/employeeFiles")
public class SalaryEmployeeFilesController extends BaseController
{
    private static final Logger logger = LoggerFactory.getLogger(SalaryEmployeeFilesController.class);
    
    @Autowired
    private ISalaryEmployeeFilesService salaryEmployeeFilesService;

    /**
     * 查询员工薪酬档案列表
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:list')")
    @GetMapping("/list")
    public TableDataInfo list(SalaryEmployeeFiles salaryEmployeeFiles)
    {
        startPage();
        List<SalaryEmployeeFiles> list = salaryEmployeeFilesService.selectSalaryEmployeeFilesList(salaryEmployeeFiles);
        return getDataTable(list);
    }

    /**
     * 导出员工薪酬档案列表
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:export')")
    @Log(title = "员工薪酬档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SalaryEmployeeFiles salaryEmployeeFiles)
    {
        List<SalaryEmployeeFiles> list = salaryEmployeeFilesService.selectSalaryEmployeeFilesList(salaryEmployeeFiles);
        ExcelUtil<SalaryEmployeeFiles> util = new ExcelUtil<SalaryEmployeeFiles>(SalaryEmployeeFiles.class);
        util.exportExcel(response, list, "员工薪酬档案数据");
    }

    /**
     * 获取员工薪酬档案详细信息
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        logger.debug("查询员工薪酬档案详情：id={}", id);
        SalaryEmployeeFiles result = salaryEmployeeFilesService.selectSalaryEmployeeFilesById(id);
        return AjaxResult.success(result);
    }

    /**
     * 新增员工薪酬档案
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:add')")
    @Log(title = "员工薪酬档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SalaryEmployeeFiles salaryEmployeeFiles)
    {
        logger.debug("新增员工薪酬档案：empName={}", salaryEmployeeFiles.getEmpName());
        try {
            int result = salaryEmployeeFilesService.insertSalaryEmployeeFiles(salaryEmployeeFiles);
            if (result > 0) {
                logger.info("员工薪酬档案新增成功：id={}", salaryEmployeeFiles.getId());
                return AjaxResult.success("员工薪酬档案新增成功");
            } else {
                logger.warn("员工薪酬档案新增失败：result={}", result);
                return AjaxResult.error("员工薪酬档案新增失败");
            }
        } catch (Exception e) {
            logger.error("员工薪酬档案新增异常", e);
            return AjaxResult.error("新增员工薪酬档案失败：" + e.getMessage());
        }
    }

    /**
     * 修改员工薪酬档案
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:edit')")
    @Log(title = "员工薪酬档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SalaryEmployeeFiles salaryEmployeeFiles)
    {
        logger.debug("修改员工薪酬档案：id={}", salaryEmployeeFiles.getId());
        try {
            int result = salaryEmployeeFilesService.updateSalaryEmployeeFiles(salaryEmployeeFiles);
            if (result > 0) {
                logger.info("员工薪酬档案修改成功：id={}", salaryEmployeeFiles.getId());
                return AjaxResult.success("员工薪酬档案修改成功");
            } else {
                logger.warn("员工薪酬档案修改失败：result={}", result);
                return AjaxResult.error("员工薪酬档案修改失败");
            }
        } catch (Exception e) {
            logger.error("员工薪酬档案修改异常", e);
            return AjaxResult.error("修改员工薪酬档案失败：" + e.getMessage());
        }
    }

    /**
     * 删除员工薪酬档案
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:remove')")
    @Log(title = "员工薪酬档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        logger.debug("删除员工薪酬档案：ids={}", (Object) ids);
        try {
            int result = salaryEmployeeFilesService.deleteSalaryEmployeeFilesByIds(ids);
            if (result > 0) {
                logger.info("员工薪酬档案删除成功：删除数量={}", result);
                return AjaxResult.success("员工薪酬档案删除成功");
            } else {
                logger.warn("员工薪酬档案删除失败：result={}", result);
                return AjaxResult.error("员工薪酬档案删除失败");
            }
        } catch (Exception e) {
            logger.error("员工薪酬档案删除异常", e);
            return AjaxResult.error("删除员工薪酬档案失败：" + e.getMessage());
        }
    }

    /**
     * 查询员工当前生效的薪酬方案
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:query')")
    @GetMapping("/currentActivePlan/{empId}")
    public AjaxResult getCurrentActivePlan(@PathVariable("empId") Long empId)
    {
        logger.debug("查询员工当前生效的薪酬方案：empId={}", empId);
        SalaryEmployeeFiles currentPlan = salaryEmployeeFilesService.selectCurrentActivePlanByEmpId(empId);
        return AjaxResult.success(currentPlan);
    }

    /**
     * 查询员工的历史薪酬方案列表
     */
    @PreAuthorize("@ss.hasPermi('salary:employeeFiles:query')")
    @GetMapping("/historyPlans/{empId}")
    public TableDataInfo getHistoryPlans(@PathVariable("empId") Long empId)
    {
        logger.debug("查询员工的历史薪酬方案列表：empId={}", empId);
        List<SalaryEmployeeFiles> list = salaryEmployeeFilesService.selectHistoryPlansByEmpId(empId);
        return getDataTable(list);
    }
}