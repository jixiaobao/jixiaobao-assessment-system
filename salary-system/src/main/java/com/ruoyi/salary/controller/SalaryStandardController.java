package com.ruoyi.salary.controller;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.salary.domain.SalaryStandard;
import com.ruoyi.salary.service.ISalaryStandardService;

/**
 * 薪酬标准信息Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/salary/standard")
public class SalaryStandardController extends BaseController
{
    @Autowired
    private ISalaryStandardService salaryStandardService;

    /**
     * 查询薪酬标准列表
     */
    @PreAuthorize("@ss.hasPermi('system:standard:list')")
    @GetMapping("/list")
    public TableDataInfo list(SalaryStandard salaryStandard) {
        startPage();
        List<SalaryStandard> list = salaryStandardService.selectSalaryStandardList(salaryStandard);
        return getDataTable(list);
    }

    /**
     * 导出薪酬标准列表
     */
    @PreAuthorize("@ss.hasPermi('system:standard:export')")
    @Log(title = "薪酬标准", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(SalaryStandard salaryStandard) {
        List<SalaryStandard> list = salaryStandardService.selectSalaryStandardList(salaryStandard);
        ExcelUtil<SalaryStandard> util = new ExcelUtil<SalaryStandard>(SalaryStandard.class);
        return util.exportExcel(list, "薪酬标准数据");
    }

    /**
     * 获取薪酬标准详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:standard:query')")
    @GetMapping(value = "/{standardId}")
    public AjaxResult getInfo(@PathVariable("standardId") Long standardId) {
        return AjaxResult.success(salaryStandardService.selectSalaryStandardById(standardId));
    }

    /**
     * 新增薪酬标准
     */
    @PreAuthorize("@ss.hasPermi('system:standard:add')")
    @Log(title = "薪酬标准", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SalaryStandard salaryStandard) {
        // 添加额外的业务校验
        if (salaryStandard.getPostId() == null) {
            return AjaxResult.error("关联岗位不能为空");
        }
        
        // 检查名称是否唯一
        boolean result = salaryStandardService.checkStandardNameUnique(salaryStandard);
        if (result) {
            return AjaxResult.error("新增薪酬标准'" + salaryStandard.getStandardName() + "'失败，标准名称已存在");
        }
        salaryStandard.setCreateBy(getUsername());
        return toAjax(salaryStandardService.insertSalaryStandard(salaryStandard));
    }

    /**
     * 修改薪酬标准
     */
    @PreAuthorize("@ss.hasPermi('system:standard:edit')")
    @Log(title = "薪酬标准", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SalaryStandard salaryStandard) {
        // 检查名称是否唯一
        boolean result = salaryStandardService.checkStandardNameUnique(salaryStandard);
        if (result) {
            return AjaxResult.error("修改薪酬标准'" + salaryStandard.getStandardName() + "'失败，标准名称已存在");
        }
        salaryStandard.setUpdateBy(getUsername());
        return toAjax(salaryStandardService.updateSalaryStandard(salaryStandard));
    }

    /**
     * 删除薪酬标准
     */
    @PreAuthorize("@ss.hasPermi('system:standard:remove')")
    @Log(title = "薪酬标准", businessType = BusinessType.DELETE)
    @DeleteMapping("/{standardIds}")
    public AjaxResult remove(@PathVariable Long[] standardIds) {
        return toAjax(salaryStandardService.deleteSalaryStandardByIds(standardIds));
    }
}