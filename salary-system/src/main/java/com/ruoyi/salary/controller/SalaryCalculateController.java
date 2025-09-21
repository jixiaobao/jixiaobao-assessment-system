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
import com.ruoyi.salary.domain.SalaryCalculateRecord;
import com.ruoyi.salary.domain.SalaryCalculateDetail;
import com.ruoyi.salary.service.ISalaryCalculateService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 薪酬计算Controller
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/salary/calculate")
public class SalaryCalculateController extends BaseController
{
    private static final Logger logger = LoggerFactory.getLogger(SalaryCalculateController.class);
    
    @Autowired
    private ISalaryCalculateService salaryCalculateService;

    /**
     * 查询薪酬计算记录列表
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:list')")
    @GetMapping("/list")
    public TableDataInfo list(SalaryCalculateRecord salaryCalculateRecord)
    {
        startPage();
        List<SalaryCalculateRecord> list = salaryCalculateService.selectSalaryCalculateRecordList(salaryCalculateRecord);
        return getDataTable(list);
    }

    /**
     * 导出薪酬计算记录列表
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:export')")
    @Log(title = "薪酬计算记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SalaryCalculateRecord salaryCalculateRecord)
    {
        List<SalaryCalculateRecord> list = salaryCalculateService.selectSalaryCalculateRecordList(salaryCalculateRecord);
        ExcelUtil<SalaryCalculateRecord> util = new ExcelUtil<SalaryCalculateRecord>(SalaryCalculateRecord.class);
        util.exportExcel(response, list, "薪酬计算记录数据");
    }

    /**
     * 获取薪酬计算记录详细信息
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:query')")
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        logger.debug("查询薪酬计算记录详情：recordId={}", recordId);
        SalaryCalculateRecord result = salaryCalculateService.selectSalaryCalculateRecordById(recordId);
        return AjaxResult.success(result);
    }

    /**
     * 查询薪酬计算明细列表
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:detailList')")
    @GetMapping("/detail/list")
    public TableDataInfo detailList(SalaryCalculateDetail salaryCalculateDetail)
    {
        startPage();
        List<SalaryCalculateDetail> list = salaryCalculateService.selectSalaryCalculateDetailList(salaryCalculateDetail);
        return getDataTable(list);
    }
    
    /**
     * 根据记录ID查询薪酬计算明细
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:detail')")
    @GetMapping("/detail/{recordId}")
    public AjaxResult getDetailByRecordId(@PathVariable("recordId") Long recordId)
    {
        logger.debug("查询薪酬计算明细：recordId={}", recordId);
        List<SalaryCalculateDetail> list = salaryCalculateService.selectSalaryCalculateDetailByRecordId(recordId);
        return AjaxResult.success(list);
    }

    /**
     * 执行月度薪酬核算
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:add')")
    @Log(title = "薪酬计算", businessType = BusinessType.INSERT)
    @PostMapping("/calculate")
    public AjaxResult calculate(@RequestBody SalaryCalculateRecord salaryCalculateRecord)
    {
        String period = salaryCalculateRecord.getPeriod();
        logger.info("执行月度薪酬核算请求：账期={}", period);
        
        try {
            if (period == null || period.isEmpty()) {
                logger.warn("账期不能为空");
                return AjaxResult.error("账期不能为空");
            }
            
            int result = salaryCalculateService.calculateMonthlySalary(period);
            
            if (result == 1) {
                logger.info("月度薪酬核算成功：账期={}", period);
                return AjaxResult.success("月度薪酬核算成功，系统正在后台处理，请稍后查看结果");
            } else if (result == -1) {
                logger.warn("月度薪酬核算失败：该账期已存在计算记录：账期={}", period);
                return AjaxResult.error("该账期已存在计算记录，不允许重复计算");
            } else {
                logger.error("月度薪酬核算失败：账期={}, result={}", period, result);
                return AjaxResult.error("月度薪酬核算失败，请查看日志获取详细信息");
            }
        } catch (Exception e) {
            logger.error("月度薪酬核算异常：账期={}", period, e);
            return AjaxResult.error("月度薪酬核算失败：" + e.getMessage());
        }
    }

    /**
     * 审核薪酬计算结果
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:audit')")
    @Log(title = "薪酬计算", businessType = BusinessType.UPDATE)
    @PutMapping("/audit/{recordId}")
    public AjaxResult audit(@PathVariable("recordId") Long recordId)
    {
        logger.info("审核薪酬计算记录请求：recordId={}", recordId);
        
        try {
            int result = salaryCalculateService.auditSalaryCalculateRecord(recordId);
            
            if (result == 1) {
                logger.info("薪酬计算记录审核成功：recordId={}", recordId);
                return AjaxResult.success("薪酬计算记录审核成功");
            } else if (result == -1) {
                logger.warn("薪酬计算记录审核失败：记录不存在：recordId={}", recordId);
                return AjaxResult.error("薪酬计算记录不存在");
            } else if (result == -2) {
                logger.warn("薪酬计算记录审核失败：状态不允许审核：recordId={}", recordId);
                return AjaxResult.error("只有计算完成的记录才能审核");
            } else {
                logger.error("薪酬计算记录审核失败：recordId={}, result={}", recordId, result);
                return AjaxResult.error("薪酬计算记录审核失败");
            }
        } catch (Exception e) {
            logger.error("薪酬计算记录审核异常：recordId={}", recordId, e);
            return AjaxResult.error("薪酬计算记录审核失败：" + e.getMessage());
        }
    }

    /**
     * 确认发放薪酬
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:pay')")
    @Log(title = "薪酬计算", businessType = BusinessType.UPDATE)
    @PutMapping("/pay/{recordId}")
    public AjaxResult pay(@PathVariable("recordId") Long recordId)
    {
        logger.info("确认发放薪酬请求：recordId={}", recordId);
        
        try {
            int result = salaryCalculateService.confirmSalaryPayment(recordId);
            
            if (result == 1) {
                logger.info("薪酬发放确认成功：recordId={}", recordId);
                return AjaxResult.success("薪酬发放确认成功");
            } else if (result == -1) {
                logger.warn("薪酬发放确认失败：记录不存在：recordId={}", recordId);
                return AjaxResult.error("薪酬计算记录不存在");
            } else if (result == -2) {
                logger.warn("薪酬发放确认失败：状态不允许发放：recordId={}", recordId);
                return AjaxResult.error("只有已审核的记录才能确认发放");
            } else {
                logger.error("薪酬发放确认失败：recordId={}, result={}", recordId, result);
                return AjaxResult.error("薪酬发放确认失败");
            }
        } catch (Exception e) {
            logger.error("薪酬发放确认异常：recordId={}", recordId, e);
            return AjaxResult.error("薪酬发放确认失败：" + e.getMessage());
        }
    }

    /**
     * 删除薪酬计算记录
     */
    @PreAuthorize("@ss.hasPermi('salary:calculate:remove')")
    @Log(title = "薪酬计算记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        logger.info("删除薪酬计算记录请求：recordIds={}", (Object)recordIds);
        
        try {
            int result = salaryCalculateService.deleteSalaryCalculateRecordByIds(recordIds);
            
            if (result > 0) {
                logger.info("薪酬计算记录删除成功：数量={}", result);
                return AjaxResult.success("薪酬计算记录删除成功");
            } else {
                logger.error("薪酬计算记录删除失败：result={}", result);
                return AjaxResult.error("薪酬计算记录删除失败");
            }
        } catch (Exception e) {
            logger.error("薪酬计算记录删除异常", e);
            return AjaxResult.error("薪酬计算记录删除失败：" + e.getMessage());
        }
    }
}