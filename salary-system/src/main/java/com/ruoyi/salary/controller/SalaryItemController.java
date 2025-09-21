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
import com.ruoyi.salary.domain.SalaryItem;
import com.ruoyi.salary.service.ISalaryItemService;


/**
 * 薪酬项目信息Controller
 */
@RestController
@RequestMapping("/system/item")
public class SalaryItemController extends BaseController
{
    @Autowired
    private ISalaryItemService salaryItemService;

    /**
     * 获取薪酬项目列表
     */
    @PreAuthorize("@ss.hasPermi('system:item:list')")
    @GetMapping("/list")
    public TableDataInfo list(SalaryItem salaryItem)
    {
        startPage();
        List<SalaryItem> list = salaryItemService.selectSalaryItemList(salaryItem);
        return getDataTable(list);
    }

    /**
     * 导出薪酬项目列表
     */
    @PreAuthorize("@ss.hasPermi('system:item:export')")
    @Log(title = "薪酬项目", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult export(SalaryItem salaryItem)
    {
        List<SalaryItem> list = salaryItemService.selectSalaryItemList(salaryItem);
        ExcelUtil<SalaryItem> util = new ExcelUtil<SalaryItem>(SalaryItem.class);
        return util.exportExcel(list, "薪酬项目数据");
    }

    /**
     * 获取薪酬项目详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:item:query')")
    @GetMapping(value = "/{itemId}")
    public AjaxResult getInfo(@PathVariable("itemId") Long itemId)
    {
        return AjaxResult.success(salaryItemService.selectSalaryItemById(itemId));
    }

    /**
     * 新增薪酬项目
     */
    @PreAuthorize("@ss.hasPermi('system:item:add')")
    @Log(title = "薪酬项目", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody SalaryItem salaryItem)
    {
        if ("1".equals(salaryItemService.checkItemCodeUnique(salaryItem)))
        {
            return AjaxResult.error("新增薪酬项目'" + salaryItem.getItemName() + "'失败，项目编码已存在");
        }
        else if ("1".equals(salaryItemService.checkItemNameUnique(salaryItem)))
        {
            return AjaxResult.error("新增薪酬项目'" + salaryItem.getItemName() + "'失败，项目名称已存在");
        }
        salaryItem.setCreateBy(getUsername());
        return toAjax(salaryItemService.insertSalaryItem(salaryItem));
    }

    /**
     * 修改薪酬项目
     */
    @PreAuthorize("@ss.hasPermi('system:item:edit')")
    @Log(title = "薪酬项目", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody SalaryItem salaryItem)
    {
        if ("1".equals(salaryItemService.checkItemCodeUnique(salaryItem)))
        {
            return AjaxResult.error("修改薪酬项目'" + salaryItem.getItemName() + "'失败，项目编码已存在");
        }
        else if ("1".equals(salaryItemService.checkItemNameUnique(salaryItem)))
        {
            return AjaxResult.error("修改薪酬项目'" + salaryItem.getItemName() + "'失败，项目名称已存在");
        }
        salaryItem.setUpdateBy(getUsername());
        return toAjax(salaryItemService.updateSalaryItem(salaryItem));
    }

    /**
     * 删除薪酬项目
     */
    @PreAuthorize("@ss.hasPermi('system:item:remove')")
    @Log(title = "薪酬项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(salaryItemService.deleteSalaryItemByIds(itemIds));
    }
}