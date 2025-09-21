package com.ruoyi.web.controller.system;

import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.salary.domain.SalaryItem;
import com.ruoyi.salary.service.ISalaryItemService;

/**
 * 薪酬项目信息控制器（管理端）
 */
@RestController
@RequestMapping("/salary/item")
public class AdminSalaryItemController extends BaseController
{
    @Autowired
    private ISalaryItemService salaryItemService;

    /**
     * 获取薪酬项目列表
     */
    @PreAuthorize("@ss.hasPermi('salary:item:list')")
    @GetMapping("/list")
    public TableDataInfo list(SalaryItem salaryItem)
    {
        startPage();
        List<SalaryItem> list = salaryItemService.selectSalaryItemList(salaryItem);
        return getDataTable(list);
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
     * 新增薪酬项目 - 简化版，暂不包含唯一性校验
     */
    @PreAuthorize("@ss.hasPermi('system:item:add')")
    @PostMapping
    public AjaxResult add(@RequestBody SalaryItem salaryItem)
    {
        salaryItem.setCreateBy(getUsername());
        return toAjax(salaryItemService.insertSalaryItem(salaryItem));
    }

    /**
     * 修改薪酬项目 - 简化版，暂不包含唯一性校验
     */
    @PreAuthorize("@ss.hasPermi('system:item:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody SalaryItem salaryItem)
    {
        salaryItem.setUpdateBy(getUsername());
        return toAjax(salaryItemService.updateSalaryItem(salaryItem));
    }

    /**
     * 删除薪酬项目
     */
    @PreAuthorize("@ss.hasPermi('system:item:remove')")
    @DeleteMapping("/{itemIds}")
    public AjaxResult remove(@PathVariable Long[] itemIds)
    {
        return toAjax(salaryItemService.deleteSalaryItemByIds(itemIds));
    }
}