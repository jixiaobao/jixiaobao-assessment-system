package com.ruoyi.web.controller.system.s360;

import java.util.List;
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
import com.ruoyi.system.s360.domain.SysAssessmentPlan;
import com.ruoyi.system.s360.service.ISysAssessmentPlanService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 360度绩效考评方案Controller
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
@RestController
@RequestMapping("/system/s360/plan")
public class SysAssessmentPlanController extends BaseController
{
    @Autowired
    private ISysAssessmentPlanService sysAssessmentPlanService;

    /**
     * 查询360度绩效考评方案列表
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysAssessmentPlan sysAssessmentPlan)
    {
        startPage();
        List<SysAssessmentPlan> list = sysAssessmentPlanService.selectSysAssessmentPlanList(sysAssessmentPlan);
        return getDataTable(list);
    }

    /**
     * 导出360度绩效考评方案列表
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:export')")
    @Log(title = "360度绩效考评方案", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(SysAssessmentPlan sysAssessmentPlan)
    {
        List<SysAssessmentPlan> list = sysAssessmentPlanService.selectSysAssessmentPlanList(sysAssessmentPlan);
        ExcelUtil<SysAssessmentPlan> util = new ExcelUtil<SysAssessmentPlan>(SysAssessmentPlan.class);
        return util.exportExcel(list, "360度绩效考评方案数据");
    }

    /**
     * 获取360度绩效考评方案详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:query')")
    @GetMapping(value = "/{planId}")
    public AjaxResult getInfo(@PathVariable("planId") Long planId)
    {
        return success(sysAssessmentPlanService.selectSysAssessmentPlanByPlanId(planId));
    }

    /**
     * 新增360度绩效考评方案
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:add')")
    @Log(title = "360度绩效考评方案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysAssessmentPlan sysAssessmentPlan)
    {
        return toAjax(sysAssessmentPlanService.insertSysAssessmentPlan(sysAssessmentPlan));
    }

    /**
     * 修改360度绩效考评方案
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:edit')")
    @Log(title = "360度绩效考评方案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysAssessmentPlan sysAssessmentPlan)
    {
        return toAjax(sysAssessmentPlanService.updateSysAssessmentPlan(sysAssessmentPlan));
    }

    /**
     * 删除360度绩效考评方案
     */
    @PreAuthorize("@ss.hasPermi('system:s360:plan:remove')")
    @Log(title = "360度绩效考评方案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{planIds}")
    public AjaxResult remove(@PathVariable Long[] planIds)
    {
        return toAjax(sysAssessmentPlanService.deleteSysAssessmentPlanByPlanIds(planIds));
    }
}