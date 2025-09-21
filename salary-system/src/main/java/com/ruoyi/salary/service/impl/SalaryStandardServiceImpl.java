package com.ruoyi.salary.service.impl;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.salary.mapper.SalaryStandardMapper;
import com.ruoyi.salary.mapper.SalaryStandardDetailMapper;
import com.ruoyi.salary.domain.SalaryStandard;
import com.ruoyi.salary.domain.SalaryStandardDetail;
import com.ruoyi.salary.service.ISalaryStandardService;

/**
 * 薪酬标准信息Service业务层处理
 * 实现级联保存功能：先保存主表，再保存附表
 * 
 * @author ruoyi
 */
@Service
public class SalaryStandardServiceImpl implements ISalaryStandardService
{
    private static final Logger logger = LoggerFactory.getLogger(SalaryStandardServiceImpl.class);
    
    @Autowired
    private SalaryStandardMapper salaryStandardMapper;

    @Autowired
    private SalaryStandardDetailMapper salaryStandardDetailMapper;

    /**
     * 查询薪酬标准信息
     * 
     * @param standardId 薪酬标准信息主键
     * @return 薪酬标准信息
     */
    @Override
    public SalaryStandard selectSalaryStandardById(Long standardId)
    {
        if (standardId == null || standardId <= 0) {
            logger.warn("查询参数无效：standardId = {}", standardId);
            return null;
        }
        
        // 查询主表信息
        SalaryStandard salaryStandard = salaryStandardMapper.selectSalaryStandardById(standardId);
        if (salaryStandard != null)
        {
            // 查询对应的明细表信息
            List<SalaryStandardDetail> detailList = salaryStandardDetailMapper.selectSalaryStandardDetailByStandardId(standardId);
            salaryStandard.setDetailList(detailList);
        }
        return salaryStandard;
    }

    /**
     * 查询薪酬标准信息列表
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 薪酬标准信息集合
     */
    @Override
    public List<SalaryStandard> selectSalaryStandardList(SalaryStandard salaryStandard)
    {
        return salaryStandardMapper.selectSalaryStandardList(salaryStandard);
    }

    /**
     * 新增薪酬标准信息（级联保存）
     * 先保存主表，获取主键后再保存附表
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertSalaryStandard(SalaryStandard salaryStandard)
    {
        // 参数校验
        if (salaryStandard == null || StringUtils.isEmpty(salaryStandard.getStandardName())) {
            logger.error("新增薪酬标准参数无效：标准名称不能为空");
            throw new IllegalArgumentException("薪酬标准名称不能为空");
        }
        
        if (salaryStandard.getPostId() == null) {
            logger.error("新增薪酬标准参数无效：关联岗位不能为空");
            throw new IllegalArgumentException("关联岗位不能为空");
        }
        
        // 校验名称唯一性
        boolean isUnique = !checkStandardNameUnique(salaryStandard);
        if (!isUnique) {
            logger.error("薪酬标准名称已存在：{}", salaryStandard.getStandardName());
            throw new RuntimeException("薪酬标准名称已存在");
        }
        
        // 确保postName有值，避免数据库错误
        if (StringUtils.isEmpty(salaryStandard.getPostName())) {
            salaryStandard.setPostName("");
            logger.warn("岗位名称为空，已设置为空字符串");
        }
        
        try {
            logger.info("开始插入薪酬标准主表数据：{}", salaryStandard.getStandardName());
            
            // 第一步：新增薪酬标准主表
            int rows = salaryStandardMapper.insertSalaryStandard(salaryStandard);
            
            // 检查主表是否插入成功并返回了主键
            if (rows > 0 && salaryStandard.getStandardId() != null) {
                logger.info("薪酬标准主表插入成功，ID：{}", salaryStandard.getStandardId());
                
                // 第二步：新增薪酬标准明细表
                try {
                    insertSalaryStandardDetail(salaryStandard);
                } catch (Exception e) {
                    logger.error("插入薪酬标准明细数据失败：{}", e.getMessage(), e);
                    // 抛出异常，触发事务回滚
                    throw new RuntimeException("保存薪酬标准明细失败：" + e.getMessage(), e);
                }
            } else {
                logger.error("薪酬标准主表插入失败，影响行数：{}", rows);
                throw new RuntimeException("保存薪酬标准失败：未返回有效主键");
            }
            
            return rows;
        } catch (Exception e) {
            logger.error("新增薪酬标准信息失败：{}", e.getMessage(), e);
            // 事务会自动回滚
            throw e;
        }
    }

    /**
     * 修改薪酬标准信息
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateSalaryStandard(SalaryStandard salaryStandard)
    {
        
        if (salaryStandard == null || salaryStandard.getStandardId() == null || salaryStandard.getStandardId() <= 0) {
            logger.error("修改薪酬标准参数无效：ID为空或无效");
            throw new IllegalArgumentException("薪酬标准ID不能为空");
        }
        
        try {
            logger.info("开始更新薪酬标准数据：ID = {}", salaryStandard.getStandardId());
            
            // 确保postName有值，避免数据库错误
            if (StringUtils.isEmpty(salaryStandard.getPostName())) {
                salaryStandard.setPostName("");
            }
            
            // 校验名称唯一性（排除当前记录）
            boolean isUnique = !checkStandardNameUnique(salaryStandard);
            if (!isUnique) {
                logger.error("薪酬标准名称已存在：{}", salaryStandard.getStandardName());
                throw new RuntimeException("薪酬标准名称已存在");
            }
            
            // 第一步：删除旧的薪酬标准明细表数据
            try {
                salaryStandardDetailMapper.deleteSalaryStandardDetailByStandardId(salaryStandard.getStandardId());
                logger.info("已删除旧的薪酬标准明细数据：ID = {}", salaryStandard.getStandardId());
            } catch (Exception e) {
                logger.error("删除旧的薪酬标准明细失败：{}", e.getMessage());
                throw new RuntimeException("更新薪酬标准失败：无法删除旧明细数据", e);
            }
            
            // 第二步：新增新的薪酬标准明细表数据
            insertSalaryStandardDetail(salaryStandard);
            
            // 第三步：更新薪酬标准主表
            int rows = salaryStandardMapper.updateSalaryStandard(salaryStandard);
            if (rows <= 0) {
                logger.error("薪酬标准主表更新失败，影响行数：{}", rows);
                throw new RuntimeException("更新薪酬标准失败：主表数据未更新");
            }
            
            logger.info("薪酬标准更新完成：ID = {}, 影响行数 = {}", salaryStandard.getStandardId(), rows);
            return rows;
        } catch (Exception e) {
            logger.error("修改薪酬标准信息失败：{}", e.getMessage(), e);
            // 事务会自动回滚
            throw e;
        }
    }

    /**
     * 批量删除薪酬标准信息
     * 
     * @param standardIds 需要删除的数据主键集合
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSalaryStandardByIds(Long[] standardIds)
    {
        if (standardIds == null || standardIds.length == 0) {
            logger.warn("删除薪酬标准参数无效：standardIds为空");
            return 0;
        }
        
        try {
            logger.info("开始批量删除薪酬标准，共 {} 条记录", standardIds.length);
            
            // 第一步：删除薪酬标准明细表数据
            try {
                salaryStandardDetailMapper.deleteSalaryStandardDetailByStandardIds(standardIds);
                logger.info("已删除薪酬标准明细表数据");
            } catch (Exception e) {
                logger.error("删除薪酬标准明细表数据失败：{}", e.getMessage());
                throw new RuntimeException("批量删除薪酬标准失败：无法删除明细数据", e);
            }
            
            // 第二步：删除薪酬标准主表数据
            int rows = salaryStandardMapper.deleteSalaryStandardByIds(standardIds);
            logger.info("薪酬标准批量删除完成，影响行数 = {}", rows);
            
            return rows;
        } catch (Exception e) {
            logger.error("批量删除薪酬标准信息失败：{}", e.getMessage(), e);
            // 事务会自动回滚
            throw e;
        }
    }

    /**
     * 删除薪酬标准信息信息
     * 
     * @param standardId 薪酬标准信息主键
     * @return 结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteSalaryStandardById(Long standardId)
    {
        if (standardId == null || standardId <= 0) {
            logger.warn("删除薪酬标准参数无效：standardId = {}", standardId);
            return 0;
        }
        
        try {
            logger.info("开始删除薪酬标准：ID = {}", standardId);
            
            // 第一步：删除薪酬标准明细表数据
            try {
                salaryStandardDetailMapper.deleteSalaryStandardDetailByStandardId(standardId);
                logger.info("已删除薪酬标准明细表数据");
            } catch (Exception e) {
                logger.error("删除薪酬标准明细表数据失败：{}", e.getMessage());
                throw new RuntimeException("删除薪酬标准失败：无法删除明细数据", e);
            }
            
            // 第二步：删除薪酬标准主表数据
            int rows = salaryStandardMapper.deleteSalaryStandardById(standardId);
            logger.info("薪酬标准删除完成，影响行数 = {}", rows);
            
            return rows;
        } catch (Exception e) {
            logger.error("删除薪酬标准信息失败：{}", e.getMessage(), e);
            // 事务会自动回滚
            throw e;
        }
    }

    /**
     * 校验标准名称是否唯一
     * 
     * @param salaryStandard 薪酬标准信息
     * @return 结果 - true: 不唯一, false: 唯一
     */
    @Override
    public boolean checkStandardNameUnique(SalaryStandard salaryStandard)
    {
        if (salaryStandard == null || StringUtils.isEmpty(salaryStandard.getStandardName())) {
            return false; // 参数无效，视为唯一
        }
        
        Long standardId = StringUtils.isNull(salaryStandard.getStandardId()) ? -1L : salaryStandard.getStandardId();
        SalaryStandard info = salaryStandardMapper.checkStandardNameUnique(salaryStandard.getStandardName());
        if (info != null && info.getStandardId().longValue() != standardId.longValue())
        {
            return true; // 名称不唯一
        }
        return false; // 名称唯一
    }

    /**
     * 新增薪酬标准明细信息
     * 该方法在insertSalaryStandard和updateSalaryStandard方法中调用
     * 
     * @param salaryStandard 薪酬标准信息
     */
    private void insertSalaryStandardDetail(SalaryStandard salaryStandard)
    {
        List<SalaryStandardDetail> detailList = salaryStandard.getDetailList();
        if (StringUtils.isNotEmpty(detailList))
        {
            logger.info("开始处理薪酬标准明细数据，共 {} 条记录", detailList.size());
            
            // 创建一个有效的明细列表，过滤掉无效的记录
            List<SalaryStandardDetail> validDetails = new ArrayList<>();
            
            // 设置明细的标准ID并进行数据校验
            for (SalaryStandardDetail detail : detailList)
            {
                if (detail != null) {
                    try {
                        detail.setStandardId(salaryStandard.getStandardId());
                        
                        // 确保必填字段有默认值，防止数据库错误
                        if (detail.getItemId() == null) {
                            detail.setItemId(0L);
                        }
                        if (StringUtils.isEmpty(detail.getItemName())) {
                            detail.setItemName("");
                        }
                        if (detail.getAmount() == null) {
                            detail.setAmount(0.0);
                        }
                        if (StringUtils.isEmpty(detail.getCalculationMethod())) {
                            detail.setCalculationMethod("");
                        }
                        
                        // 添加到有效列表
                        validDetails.add(detail);
                        logger.debug("处理明细项：{} - {}", detail.getItemName(), detail.getAmount());
                    } catch (Exception e) {
                        logger.error("处理明细项失败：{}", e.getMessage());
                        // 继续处理下一个明细项，不中断整个流程
                    }
                }
            }
            
            // 批量新增有效明细
            if (!validDetails.isEmpty()) {
                try {
                    salaryStandardDetailMapper.batchSalaryStandardDetail(validDetails);
                    logger.info("成功插入 {} 条薪酬标准明细数据", validDetails.size());
                } catch (Exception e) {
                    logger.error("批量插入薪酬标准明细失败：{}", e.getMessage(), e);
                    throw new RuntimeException("保存薪酬标准明细失败：" + e.getMessage(), e);
                }
            } else {
                logger.warn("没有有效的薪酬标准明细数据需要插入");
            }
        } else {
            logger.info("薪酬标准没有明细数据");
        }
    }
}