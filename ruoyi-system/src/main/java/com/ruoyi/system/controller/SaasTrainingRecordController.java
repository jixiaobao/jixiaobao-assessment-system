package com.ruoyi.system.controller;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.system.domain.SaasTrainingRecord;
import com.ruoyi.system.service.ISaasTrainingRecordService;

/**
 * 培训记录Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/system/training")  // 修改路径以避免冲突
public class SaasTrainingRecordController extends BaseController
{
    @Autowired
    private ISaasTrainingRecordService saasTrainingRecordService;

    /**
     * 获取培训记录列表
     */
    @GetMapping("/list")
    @Log(title = "培训记录查询", businessType = BusinessType.OTHER)
    public TableDataInfo list(SaasTrainingRecord saasTrainingRecord)
    {
        startPage();
        List<SaasTrainingRecord> list = saasTrainingRecordService.selectSaasTrainingRecordList(saasTrainingRecord);
        return getDataTable(list);
    }

    /**
     * 获取培训记录详细
     */
    @GetMapping("/{id}")
    @Log(title = "培训记录详情", businessType = BusinessType.OTHER)
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return AjaxResult.success(saasTrainingRecordService.selectSaasTrainingRecordById(id));
    }

    /**
     * 新增培训记录
     */
    @PostMapping
    @Log(title = "培训记录新增", businessType = BusinessType.INSERT)
    public AjaxResult add(@RequestBody SaasTrainingRecord saasTrainingRecord)
    {
        saasTrainingRecord.setCreateBy(getUsername());
        saasTrainingRecord.setCreateTime(new Date());
        saasTrainingRecord.setUpdateBy(getUsername());
        saasTrainingRecord.setUpdateTime(new Date());
        // 设置默认租户ID为1
        if (saasTrainingRecord.getTenantId() == null) {
            saasTrainingRecord.setTenantId(1L);
        }
        return toAjax(saasTrainingRecordService.insertSaasTrainingRecord(saasTrainingRecord));
    }

    /**
     * 修改培训记录
     */
    @PutMapping
    @Log(title = "培训记录修改", businessType = BusinessType.UPDATE)
    public AjaxResult edit(@RequestBody SaasTrainingRecord saasTrainingRecord)
    {
        saasTrainingRecord.setUpdateBy(getUsername());
        saasTrainingRecord.setUpdateTime(new Date());
        return toAjax(saasTrainingRecordService.updateSaasTrainingRecord(saasTrainingRecord));
    }

    /**
     * 删除培训记录
     */
    @DeleteMapping("/{ids}")
    @Log(title = "培训记录删除", businessType = BusinessType.DELETE)
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(saasTrainingRecordService.deleteSaasTrainingRecordByIds(ids));
    }
}