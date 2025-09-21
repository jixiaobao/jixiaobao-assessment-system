package com.ruoyi.salary.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.salary.mapper.SalaryCalculateRecordMapper;
import com.ruoyi.salary.mapper.SalaryCalculateDetailMapper;
import com.ruoyi.salary.mapper.SalaryEmployeeFilesMapper;
import com.ruoyi.salary.mapper.SalaryEmployeeDetailMapper;
import com.ruoyi.salary.domain.SalaryCalculateRecord;
import com.ruoyi.salary.domain.SalaryCalculateDetail;
import com.ruoyi.salary.domain.SalaryEmployeeFiles;
import com.ruoyi.salary.domain.SalaryEmployeeDetail;
import com.ruoyi.salary.service.ISalaryCalculateService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 薪酬计算Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class SalaryCalculateServiceImpl implements ISalaryCalculateService 
{
    private static final Logger logger = LoggerFactory.getLogger(SalaryCalculateServiceImpl.class);
    
    @Autowired
    private SalaryCalculateRecordMapper salaryCalculateRecordMapper;

    @Autowired
    private SalaryCalculateDetailMapper salaryCalculateDetailMapper;
    
    @Autowired
    private SalaryEmployeeFilesMapper salaryEmployeeFilesMapper;
    
    @Autowired
    private SalaryEmployeeDetailMapper salaryEmployeeDetailMapper;

    /**
     * 查询薪酬计算记录
     */
    @Override
    public SalaryCalculateRecord selectSalaryCalculateRecordById(Long recordId)
    {
        SalaryCalculateRecord record = salaryCalculateRecordMapper.selectSalaryCalculateRecordById(recordId);
        if (record != null) {
            // 查询明细信息
            List<SalaryCalculateDetail> detailList = salaryCalculateDetailMapper.selectSalaryCalculateDetailByRecordId(recordId);
            record.setDetailList(detailList);
        }
        return record;
    }

    /**
     * 根据账期查询薪酬计算记录
     */
    @Override
    public SalaryCalculateRecord selectSalaryCalculateRecordByPeriod(String period)
    {
        return salaryCalculateRecordMapper.selectSalaryCalculateRecordByPeriod(period);
    }

    /**
     * 查询薪酬计算记录列表
     */
    @Override
    public List<SalaryCalculateRecord> selectSalaryCalculateRecordList(SalaryCalculateRecord salaryCalculateRecord)
    {
        return salaryCalculateRecordMapper.selectSalaryCalculateRecordList(salaryCalculateRecord);
    }

    /**
     * 查询薪酬计算明细列表
     */
    @Override
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailList(SalaryCalculateDetail salaryCalculateDetail)
    {
        return salaryCalculateDetailMapper.selectSalaryCalculateDetailList(salaryCalculateDetail);
    }

    /**
     * 根据记录ID查询明细列表
     */
    @Override
    public List<SalaryCalculateDetail> selectSalaryCalculateDetailByRecordId(Long recordId)
    {
        return salaryCalculateDetailMapper.selectSalaryCalculateDetailByRecordId(recordId);
    }

    /**
     * 执行月度薪酬核算
     * 核心功能：根据选定账期，计算所有员工的薪酬
     */
    @Override
    @Transactional
    public int calculateMonthlySalary(String period)
    {
        logger.info("开始执行月度薪酬核算：账期={}", period);
        
        // 1. 检查该账期是否已计算过，避免重复计算
        SalaryCalculateRecord existingRecord = selectSalaryCalculateRecordByPeriod(period);
        if (existingRecord != null) {
            logger.warn("该账期已存在计算记录，不允许重复计算：账期={}", period);
            return -1; // 表示重复计算
        }
        
        try {
            // 2. 创建新的计算记录，初始状态为计算中
            SalaryCalculateRecord record = new SalaryCalculateRecord();
            record.setPeriod(period);
            record.setCalculateDate(new Date());
            record.setStatus("0"); // 0=计算中
            record.setCreateBy(SecurityUtils.getUsername());
            
            // 3. 插入计算记录
            salaryCalculateRecordMapper.insertSalaryCalculateRecord(record);
            Long recordId = record.getRecordId();
            logger.info("创建计算记录成功：记录ID={}", recordId);
            
            // 4. 查询所有当前生效的员工薪酬方案
            SalaryEmployeeFiles query = new SalaryEmployeeFiles();
            query.setStatus("1"); // 1=当前生效方案
            List<SalaryEmployeeFiles> employeeFilesList = salaryEmployeeFilesMapper.selectSalaryEmployeeFilesList(query);
            
            int totalEmpCount = employeeFilesList.size();
            logger.info("共获取到{}名员工的生效薪酬方案", totalEmpCount);
            
            // 5. 批量处理员工薪酬计算
            List<SalaryCalculateDetail> detailList = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            for (SalaryEmployeeFiles employeeFile : employeeFilesList) {
                try {
                    // 计算单个员工的薪酬
                    SalaryCalculateDetail detail = calculateEmployeeSalary(recordId, employeeFile);
                    if (detail != null) {
                        detailList.add(detail);
                        // 累加应发总金额
                        if (detail.getGrossPay() != null) {
                            totalAmount = totalAmount.add(detail.getGrossPay());
                        }
                    }
                } catch (Exception e) {
                    // 单个员工计算失败，记录错误信息但继续处理其他员工
                    logger.error("计算员工薪酬失败：员工ID={}, 员工姓名={}", 
                                employeeFile.getEmpId(), employeeFile.getEmpName(), e);
                    
                    // 创建失败的计算明细记录
                    SalaryCalculateDetail errorDetail = new SalaryCalculateDetail();
                    errorDetail.setRecordId(recordId);
                    errorDetail.setEmpId(employeeFile.getEmpId());
                    errorDetail.setEmpName(employeeFile.getEmpName());
                    errorDetail.setDeptId(employeeFile.getDeptId());
                    errorDetail.setDeptName(employeeFile.getDeptName());
                    errorDetail.setCalculateStatus("1"); // 1=失败
                    errorDetail.setErrorMsg("计算失败：" + e.getMessage());
                    detailList.add(errorDetail);
                }
            }
            
            // 6. 批量插入计算明细
            if (!detailList.isEmpty()) {
                salaryCalculateDetailMapper.batchInsertSalaryCalculateDetail(detailList);
                logger.info("批量插入计算明细成功：数量={}", detailList.size());
            }
            
            // 7. 更新计算记录状态为计算完成
            record.setStatus("1"); // 1=计算完成
            record.setTotalEmpCount(totalEmpCount);
            record.setTotalAmount(totalAmount);
            record.setUpdateBy(SecurityUtils.getUsername());
            salaryCalculateRecordMapper.updateSalaryCalculateRecord(record);
            
            logger.info("月度薪酬核算完成：账期={}, 核算人数={}, 应发总金额={}", 
                       period, totalEmpCount, totalAmount);
            
            return 1; // 计算成功
        } catch (Exception e) {
            logger.error("月度薪酬核算失败：账期={}", period, e);
            // 事务会自动回滚
            return 0; // 计算失败
        }
    }
    
    /**
     * 计算单个员工的薪酬
     */
    private SalaryCalculateDetail calculateEmployeeSalary(Long recordId, SalaryEmployeeFiles employeeFile) {
        logger.debug("开始计算员工薪酬：员工ID={}, 员工姓名={}", 
                     employeeFile.getEmpId(), employeeFile.getEmpName());
        
        // 创建薪酬计算明细对象
        SalaryCalculateDetail detail = new SalaryCalculateDetail();
        detail.setRecordId(recordId);
        detail.setEmpId(employeeFile.getEmpId());
        detail.setEmpName(employeeFile.getEmpName());
        detail.setDeptId(employeeFile.getDeptId());
        detail.setDeptName(employeeFile.getDeptName());
        detail.setCalculateStatus("0"); // 0=成功
        
        // 查询员工薪酬明细项
        List<SalaryEmployeeDetail> employeeDetails = salaryEmployeeDetailMapper.selectSalaryEmployeeDetailByFilesId(employeeFile.getId());
        
        // 初始化各项金额为0
        BigDecimal baseSalary = BigDecimal.ZERO;
        BigDecimal postAllowance = BigDecimal.ZERO;
        BigDecimal performanceBonus = BigDecimal.ZERO;
        BigDecimal otherAllowance = BigDecimal.ZERO;
        BigDecimal pensionInsurance = BigDecimal.ZERO;
        BigDecimal medicalInsurance = BigDecimal.ZERO;
        BigDecimal unemploymentInsurance = BigDecimal.ZERO;
        BigDecimal housingFund = BigDecimal.ZERO;
        BigDecimal incomeTax = BigDecimal.ZERO;
        BigDecimal otherDeduction = BigDecimal.ZERO;
        
        // 根据薪酬项目类型计算各项金额
        for (SalaryEmployeeDetail empDetail : employeeDetails) {
            BigDecimal value = empDetail.getItemValue() != null ? empDetail.getItemValue() : BigDecimal.ZERO;
            String itemCode = empDetail.getItemCode();
            
            // 根据项目编码分配到对应字段
            if (itemCode != null) {
                switch (itemCode) {
                    case "BASE_SALARY":
                        baseSalary = value;
                        break;
                    case "POST_ALLOWANCE":
                        postAllowance = value;
                        break;
                    case "PERFORMANCE_BONUS":
                        performanceBonus = value;
                        break;
                    case "OTHER_ALLOWANCE":
                        otherAllowance = value;
                        break;
                    case "PENSION_INSURANCE":
                        pensionInsurance = value;
                        break;
                    case "MEDICAL_INSURANCE":
                        medicalInsurance = value;
                        break;
                    case "UNEMPLOYMENT_INSURANCE":
                        unemploymentInsurance = value;
                        break;
                    case "HOUSING_FUND":
                        housingFund = value;
                        break;
                    case "INCOME_TAX":
                        incomeTax = value;
                        break;
                    case "OTHER_DEDUCTION":
                        otherDeduction = value;
                        break;
                    default:
                        // 可以根据需要扩展其他项目
                        break;
                }
            }
        }
        
        // 设置各项金额
        detail.setBaseSalary(baseSalary);
        detail.setPostAllowance(postAllowance);
        detail.setPerformanceBonus(performanceBonus);
        detail.setOtherAllowance(otherAllowance);
        detail.setPensionInsurance(pensionInsurance);
        detail.setMedicalInsurance(medicalInsurance);
        detail.setUnemploymentInsurance(unemploymentInsurance);
        detail.setHousingFund(housingFund);
        detail.setIncomeTax(incomeTax);
        detail.setOtherDeduction(otherDeduction);
        
        // 计算应发合计
        BigDecimal grossPay = baseSalary.add(postAllowance).add(performanceBonus).add(otherAllowance);
        detail.setGrossPay(grossPay);
        
        // 计算扣款合计
        BigDecimal totalDeduction = pensionInsurance.add(medicalInsurance)
                .add(unemploymentInsurance).add(housingFund)
                .add(incomeTax).add(otherDeduction);
        detail.setTotalDeduction(totalDeduction);
        
        // 计算实发金额
        BigDecimal netPay = grossPay.subtract(totalDeduction);
        detail.setNetPay(netPay);
        
        logger.debug("员工薪酬计算完成：员工ID={}, 应发={}, 扣款={}, 实发={}", 
                     employeeFile.getEmpId(), grossPay, totalDeduction, netPay);
        
        return detail;
    }

    /**
     * 审核薪酬计算结果
     */
    @Override
    @Transactional
    public int auditSalaryCalculateRecord(Long recordId)
    {
        logger.info("开始审核薪酬计算记录：记录ID={}", recordId);
        
        // 检查记录是否存在
        SalaryCalculateRecord record = selectSalaryCalculateRecordById(recordId);
        if (record == null) {
            logger.warn("薪酬计算记录不存在：记录ID={}", recordId);
            return -1;
        }
        
        // 检查记录状态是否为计算完成
        if (!"1".equals(record.getStatus())) {
            logger.warn("薪酬计算记录状态不允许审核：记录ID={}, 当前状态={}", 
                       recordId, record.getStatus());
            return -2;
        }
        
        // 更新记录状态为已审核
        record.setStatus("2"); // 2=已审核
        record.setUpdateBy(SecurityUtils.getUsername());
        int result = salaryCalculateRecordMapper.updateSalaryCalculateRecord(record);
        
        if (result > 0) {
            logger.info("薪酬计算记录审核成功：记录ID={}", recordId);
        } else {
            logger.error("薪酬计算记录审核失败：记录ID={}", recordId);
        }
        
        return result;
    }

    /**
     * 确认发放薪酬
     */
    @Override
    @Transactional
    public int confirmSalaryPayment(Long recordId)
    {
        logger.info("开始确认发放薪酬：记录ID={}", recordId);
        
        // 检查记录是否存在
        SalaryCalculateRecord record = selectSalaryCalculateRecordById(recordId);
        if (record == null) {
            logger.warn("薪酬计算记录不存在：记录ID={}", recordId);
            return -1;
        }
        
        // 检查记录状态是否为已审核
        if (!"2".equals(record.getStatus())) {
            logger.warn("薪酬计算记录状态不允许确认发放：记录ID={}, 当前状态={}", 
                       recordId, record.getStatus());
            return -2;
        }
        
        // 更新记录状态为已发放
        record.setStatus("3"); // 3=已发放
        record.setUpdateBy(SecurityUtils.getUsername());
        int result = salaryCalculateRecordMapper.updateSalaryCalculateRecord(record);
        
        if (result > 0) {
            logger.info("薪酬发放确认成功：记录ID={}", recordId);
        } else {
            logger.error("薪酬发放确认失败：记录ID={}", recordId);
        }
        
        return result;
    }

    /**
     * 新增薪酬计算记录
     */
    @Override
    public int insertSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord)
    {
        salaryCalculateRecord.setCreateTime(DateUtils.getNowDate());
        return salaryCalculateRecordMapper.insertSalaryCalculateRecord(salaryCalculateRecord);
    }

    /**
     * 修改薪酬计算记录
     */
    @Override
    public int updateSalaryCalculateRecord(SalaryCalculateRecord salaryCalculateRecord)
    {
        salaryCalculateRecord.setUpdateTime(DateUtils.getNowDate());
        return salaryCalculateRecordMapper.updateSalaryCalculateRecord(salaryCalculateRecord);
    }

    /**
     * 批量删除薪酬计算记录
     */
    @Override
    @Transactional
    public int deleteSalaryCalculateRecordByIds(Long[] recordIds)
    {
        // 先删除关联的明细记录
        for (Long recordId : recordIds) {
            salaryCalculateDetailMapper.deleteSalaryCalculateDetailByRecordId(recordId);
        }
        // 再删除主记录
        return salaryCalculateRecordMapper.deleteSalaryCalculateRecordByIds(recordIds);
    }

    /**
     * 删除薪酬计算记录信息
     */
    @Override
    @Transactional
    public int deleteSalaryCalculateRecordById(Long recordId)
    {
        // 先删除关联的明细记录
        salaryCalculateDetailMapper.deleteSalaryCalculateDetailByRecordId(recordId);
        // 再删除主记录
        return salaryCalculateRecordMapper.deleteSalaryCalculateRecordById(recordId);
    }
}