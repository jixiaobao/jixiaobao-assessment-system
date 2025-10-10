package com.ruoyi.saas.controller;

import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.domain.SysSaasTrainingRecord;
import com.ruoyi.saas.context.TenantContextManager;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ISysSaasTrainingRecordService;

/**
 * 培训记录Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/training")
public class SysSaasTrainingRecordController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(SysSaasTrainingRecordController.class);
    
    @Autowired
    private ISysSaasTrainingRecordService saasTrainingRecordService;
    
    @Autowired
    private TenantContextManager tenantContextManager;

    /**
     * 获取培训记录列表
     */
    @PreAuthorize("@ss.hasPermi('saas:training:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysSaasTrainingRecord saasTrainingRecord)
    {
        startPage();
        List<SysSaasTrainingRecord> list = saasTrainingRecordService.selectSaasTrainingRecordList(saasTrainingRecord);
        return getDataTable(list);
    }

    /**
     * 根据培训记录ID获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('saas:training:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(saasTrainingRecordService.selectSaasTrainingRecordById(id));
    }

    /**
     * 新增培训记录
     */
    @PreAuthorize("@ss.hasPermi('saas:training:add')")
    @PostMapping
    public AjaxResult add(@RequestBody SysSaasTrainingRecord saasTrainingRecord)
    {
        // 设置创建人和创建时间
        saasTrainingRecord.setCreateBy(getUsername());
        saasTrainingRecord.setCreateTime(new java.util.Date());
        
        // 设置租户ID，确保数据隔离
        String currentTenantId = tenantContextManager.getTenantId();
        if (currentTenantId != null && !currentTenantId.equals("master")) {
            try {
                saasTrainingRecord.setTenantId(Long.parseLong(currentTenantId));
            } catch (NumberFormatException e) {
                log.warn("无法将租户ID转换为数字: {}", currentTenantId, e);
                // 可以设置为默认值或抛出异常，这里选择记录警告
            }
        }
        
        // 确保必填字段有值
        if (saasTrainingRecord.getStartTime() == null) {
            // 如果没有提供开始时间，默认使用当前时间
            saasTrainingRecord.setStartTime(new java.util.Date());
        }
        
        if (saasTrainingRecord.getEndTime() == null) {
            // 如果没有提供结束时间，默认使用开始时间加2小时
            if (saasTrainingRecord.getStartTime() != null) {
                Date endTime = new Date(saasTrainingRecord.getStartTime().getTime() + 2 * 60 * 60 * 1000);
                saasTrainingRecord.setEndTime(endTime);
            } else {
                // 如果开始时间也没有，默认使用当前时间加2小时
                saasTrainingRecord.setEndTime(new Date(System.currentTimeMillis() + 2 * 60 * 60 * 1000));
            }
        }
        
        return toAjax(saasTrainingRecordService.insertSaasTrainingRecord(saasTrainingRecord));
    }

    /**
     * 修改培训记录
     */
    @PutMapping
    public AjaxResult edit(@RequestBody SysSaasTrainingRecord saasTrainingRecord)
    {
        try {
            // 设置更新人和更新时间
            saasTrainingRecord.setUpdateBy(getUsername());
            saasTrainingRecord.setUpdateTime(new java.util.Date());
            
            // 获取当前租户ID并验证权限
            String currentTenantId = TenantContextHolder.getTenantId();
            if (currentTenantId != null && !currentTenantId.equals("master")) {
                try {
                    Long tenantId = Long.parseLong(currentTenantId);
                    
                    // 检查记录是否存在并且属于当前租户
                    SysSaasTrainingRecord existingRecord = saasTrainingRecordService.selectSaasTrainingRecordById(saasTrainingRecord.getId());
                    if (existingRecord == null || !existingRecord.getTenantId().equals(tenantId)) {
                        log.warn("无权修改其他租户的培训记录: 当前租户={}, 记录ID={}", currentTenantId, saasTrainingRecord.getId());
                        return AjaxResult.error("无权修改该培训记录");
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法将租户ID转换为数字: {}", currentTenantId, e);
                    return AjaxResult.error("租户信息错误");
                }
            }
            
            return toAjax(saasTrainingRecordService.updateSaasTrainingRecord(saasTrainingRecord));
        } catch (Exception e) {
            log.error("修改培训记录失败: {}", e.getMessage(), e);
            return AjaxResult.error("修改培训记录失败: " + e.getMessage());
        }
    }

    /**
     * 删除培训记录
     */
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        try {
            // 获取当前租户ID并验证权限
            String currentTenantId = TenantContextHolder.getTenantId();
            if (currentTenantId != null && !currentTenantId.equals("master")) {
                try {
                    Long tenantId = Long.parseLong(currentTenantId);
                    
                    // 检查每条记录是否属于当前租户
                    for (Long id : ids) {
                        SysSaasTrainingRecord existingRecord = saasTrainingRecordService.selectSaasTrainingRecordById(id);
                        if (existingRecord == null || !existingRecord.getTenantId().equals(tenantId)) {
                            log.warn("无权删除其他租户的培训记录: 当前租户={}, 记录ID={}", currentTenantId, id);
                            return AjaxResult.error("无权删除该培训记录");
                        }
                    }
                } catch (NumberFormatException e) {
                    log.warn("无法将租户ID转换为数字: {}", currentTenantId, e);
                    return AjaxResult.error("租户信息错误");
                }
            }
            
            return toAjax(saasTrainingRecordService.deleteSaasTrainingRecordByIds(ids));
        } catch (Exception e) {
            log.error("删除培训记录失败: {}", e.getMessage(), e);
            return AjaxResult.error("删除培训记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有培训记录（根据当前租户ID过滤）
     */
    @GetMapping("/all")
    public TableDataInfo getAllTrainingRecords()
    {
        // 根据当前租户ID进行数据过滤
        SysSaasTrainingRecord query = new SysSaasTrainingRecord();
        String currentTenantId = TenantContextHolder.getTenantId();
        if (currentTenantId != null && !currentTenantId.equals("master")) {
            try {
                query.setTenantId(Long.parseLong(currentTenantId));
            } catch (NumberFormatException e) {
                log.warn("无法将租户ID转换为数字: {}", currentTenantId, e);
            }
        }
        List<SysSaasTrainingRecord> list = saasTrainingRecordService.selectSaasTrainingRecordList(query);
        return getDataTable(list);
    }
}