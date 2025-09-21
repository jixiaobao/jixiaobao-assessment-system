package com.ruoyi.salary.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.salary.mapper.SalaryEmployeeFilesMapper;
import com.ruoyi.salary.mapper.SalaryEmployeeDetailMapper;
import com.ruoyi.salary.domain.SalaryEmployeeFiles;
import com.ruoyi.salary.domain.SalaryEmployeeDetail;
import com.ruoyi.salary.service.ISalaryEmployeeFilesService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 员工薪酬档案Service业务层处理
 * 
 * @author ruoyi
 */
@Service
public class SalaryEmployeeFilesServiceImpl implements ISalaryEmployeeFilesService 
{
    private static final Logger logger = LoggerFactory.getLogger(SalaryEmployeeFilesServiceImpl.class);
    
    @Autowired
    private SalaryEmployeeFilesMapper salaryEmployeeFilesMapper;

    @Autowired
    private SalaryEmployeeDetailMapper salaryEmployeeDetailMapper;

    /**
     * 查询员工薪酬档案
     */
    @Override
    public SalaryEmployeeFiles selectSalaryEmployeeFilesById(Long id)
    {
        SalaryEmployeeFiles salaryEmployeeFiles = salaryEmployeeFilesMapper.selectSalaryEmployeeFilesById(id);
        if (salaryEmployeeFiles != null) {
            // 查询明细信息
            List<SalaryEmployeeDetail> detailList = salaryEmployeeDetailMapper.selectSalaryEmployeeDetailByFilesId(id);
            salaryEmployeeFiles.setDetailList(detailList);
        }
        return salaryEmployeeFiles;
    }

    /**
     * 查询员工薪酬档案列表
     */
    @Override
    public List<SalaryEmployeeFiles> selectSalaryEmployeeFilesList(SalaryEmployeeFiles salaryEmployeeFiles)
    {
        return salaryEmployeeFilesMapper.selectSalaryEmployeeFilesList(salaryEmployeeFiles);
    }

    /**
     * 查询员工当前生效的薪酬方案
     */
    @Override
    public SalaryEmployeeFiles selectCurrentActivePlanByEmpId(Long empId)
    {
        return salaryEmployeeFilesMapper.selectCurrentActivePlanByEmpId(empId);
    }

    /**
     * 新增员工薪酬档案 (核心业务逻辑：历史版本管理)
     */
    @Override
    @Transactional
    public int insertSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles)
    {
        logger.debug("开始新增员工薪酬档案：员工ID={}, 标准ID={}", 
                     salaryEmployeeFiles.getEmpId(), 
                     salaryEmployeeFiles.getStandardId());
        
        // 1. 检查是否已有生效的薪酬方案，如果有，则将其标记为历史方案
        SalaryEmployeeFiles currentPlan = selectCurrentActivePlanByEmpId(salaryEmployeeFiles.getEmpId());
        if (currentPlan != null) {
            logger.debug("发现员工已有生效方案，将其标记为历史方案：方案ID={}", currentPlan.getId());
            // 设置旧方案失效日期为新方案生效日期的前一天
            Date effectiveDate = salaryEmployeeFiles.getEffectiveDate();
            if (effectiveDate != null) {
                currentPlan.setExpiryDate(DateUtils.addDays(effectiveDate, -1));
            } else {
                currentPlan.setExpiryDate(new Date());
            }
            currentPlan.setUpdateBy(SecurityUtils.getUsername());
            // 更新旧方案状态为历史方案
            salaryEmployeeFilesMapper.expireOldPlan(currentPlan);
            logger.debug("历史方案已更新：方案ID={}, 新的失效日期={}", 
                         currentPlan.getId(), 
                         currentPlan.getExpiryDate());
        }
        
        // 2. 设置新方案的状态为当前生效
        salaryEmployeeFiles.setStatus("1");
        salaryEmployeeFiles.setCreateBy(SecurityUtils.getUsername());
        
        // 3. 确保员工姓名、部门名称不为空（从前端已传递）
        // 注意：当前实现依赖前端传递完整的名称信息
        logger.debug("员工姓名：{}, 部门名称：{}, 薪酬标准名称：{}",
                    salaryEmployeeFiles.getEmpName(),
                    salaryEmployeeFiles.getDeptName(),
                    salaryEmployeeFiles.getStandardName());
        
        // 4. 保存主表信息
        int result = salaryEmployeeFilesMapper.insertSalaryEmployeeFiles(salaryEmployeeFiles);
        logger.debug("主表保存结果：{}", result);
        
        // 4. 保存明细信息
        saveEmployeeDetail(salaryEmployeeFiles);
        
        logger.debug("员工薪酬档案新增完成：档案ID={}", salaryEmployeeFiles.getId());
        return result;
    }

    /**
     * 修改员工薪酬档案
     */
    @Override
    @Transactional
    public int updateSalaryEmployeeFiles(SalaryEmployeeFiles salaryEmployeeFiles)
    {
        logger.debug("开始修改员工薪酬档案：档案ID={}", salaryEmployeeFiles.getId());
        
        // 1. 删除旧的明细信息
        salaryEmployeeDetailMapper.deleteSalaryEmployeeDetailByFilesId(salaryEmployeeFiles.getId());
        logger.debug("已删除旧的明细信息：档案ID={}", salaryEmployeeFiles.getId());
        
        // 2. 更新主表信息
        salaryEmployeeFiles.setUpdateBy(SecurityUtils.getUsername());
        int result = salaryEmployeeFilesMapper.updateSalaryEmployeeFiles(salaryEmployeeFiles);
        logger.debug("主表更新结果：{}", result);
        
        // 3. 保存新的明细信息
        saveEmployeeDetail(salaryEmployeeFiles);
        
        logger.debug("员工薪酬档案修改完成：档案ID={}", salaryEmployeeFiles.getId());
        return result;
    }

    /**
     * 批量删除员工薪酬档案
     */
    @Override
    @Transactional
    public int deleteSalaryEmployeeFilesByIds(Long[] ids)
    {
        logger.debug("开始批量删除员工薪酬档案：ID数量={}", ids.length);
        
        // 1. 删除相关明细信息
        salaryEmployeeDetailMapper.deleteSalaryEmployeeDetailByFilesIds(ids);
        logger.debug("已删除相关明细信息");
        
        // 2. 删除主表信息
        int result = salaryEmployeeFilesMapper.deleteSalaryEmployeeFilesByIds(ids);
        logger.debug("主表删除结果：{}", result);
        
        return result;
    }

    /**
     * 删除员工薪酬档案信息
     */
    @Override
    @Transactional
    public int deleteSalaryEmployeeFilesById(Long id)
    {
        logger.debug("开始删除员工薪酬档案：档案ID={}", id);
        
        // 1. 删除相关明细信息
        salaryEmployeeDetailMapper.deleteSalaryEmployeeDetailByFilesId(id);
        logger.debug("已删除相关明细信息：档案ID={}", id);
        
        // 2. 删除主表信息
        int result = salaryEmployeeFilesMapper.deleteSalaryEmployeeFilesById(id);
        logger.debug("主表删除结果：{}", result);
        
        return result;
    }

    /**
     * 查询员工的历史薪酬方案列表
     */
    @Override
    public List<SalaryEmployeeFiles> selectHistoryPlansByEmpId(Long empId)
    {
        return salaryEmployeeFilesMapper.selectHistoryPlansByEmpId(empId);
    }
    
    /**
     * 保存员工薪酬明细
     */
    private void saveEmployeeDetail(SalaryEmployeeFiles salaryEmployeeFiles)
    {
        List<SalaryEmployeeDetail> detailList = salaryEmployeeFiles.getDetailList();
        if (detailList != null && !detailList.isEmpty()) {
            logger.debug("开始保存明细信息：明细数量={}", detailList.size());
            for (SalaryEmployeeDetail detail : detailList) {
                if (detail.getItemId() != null) { // 确保项目ID不为空
                    detail.setEmpFilesId(salaryEmployeeFiles.getId());
                    logger.debug("处理明细项：项目ID={}, 金额={}", 
                                 detail.getItemId(), 
                                 detail.getItemValue());
                }
            }
            salaryEmployeeDetailMapper.batchSalaryEmployeeDetail(detailList);
            logger.debug("明细信息保存完成");
        } else {
            logger.debug("没有明细信息需要保存");
        }
    }
}