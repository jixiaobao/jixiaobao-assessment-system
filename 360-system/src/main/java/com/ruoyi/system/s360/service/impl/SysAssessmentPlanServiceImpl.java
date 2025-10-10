package com.ruoyi.system.s360.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.s360.mapper.SysAssessmentPlanMapper;
import com.ruoyi.system.s360.domain.SysAssessmentPlan;
import com.ruoyi.system.s360.service.ISysAssessmentPlanService;
import com.ruoyi.common.core.text.Convert;

/**
 * 360度绩效考评方案Service业务层处理
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
@Service
public class SysAssessmentPlanServiceImpl implements ISysAssessmentPlanService 
{
    @Autowired
    private SysAssessmentPlanMapper sysAssessmentPlanMapper;

    /**
     * 查询360度绩效考评方案
     * 
     * @param planId 360度绩效考评方案主键
     * @return 360度绩效考评方案
     */
    @Override
    public SysAssessmentPlan selectSysAssessmentPlanByPlanId(Long planId)
    {
        return sysAssessmentPlanMapper.selectSysAssessmentPlanByPlanId(planId);
    }

    /**
     * 查询360度绩效考评方案列表
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 360度绩效考评方案集合
     */
    @Override
    public List<SysAssessmentPlan> selectSysAssessmentPlanList(SysAssessmentPlan sysAssessmentPlan)
    {
        return sysAssessmentPlanMapper.selectSysAssessmentPlanList(sysAssessmentPlan);
    }

    /**
     * 新增360度绩效考评方案
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 结果
     */
    @Override
    public int insertSysAssessmentPlan(SysAssessmentPlan sysAssessmentPlan)
    {
        return sysAssessmentPlanMapper.insertSysAssessmentPlan(sysAssessmentPlan);
    }

    /**
     * 修改360度绩效考评方案
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 结果
     */
    @Override
    public int updateSysAssessmentPlan(SysAssessmentPlan sysAssessmentPlan)
    {
        return sysAssessmentPlanMapper.updateSysAssessmentPlan(sysAssessmentPlan);
    }

    /**
     * 批量删除360度绩效考评方案
     * 
     * @param planIds 需要删除的360度绩效考评方案主键集合
     * @return 结果
     */
    @Override
    public int deleteSysAssessmentPlanByPlanIds(Long[] planIds)
    {
        return sysAssessmentPlanMapper.deleteSysAssessmentPlanByPlanIds(planIds);
    }

    /**
     * 删除360度绩效考评方案信息
     * 
     * @param planId 360度绩效考评方案主键
     * @return 结果
     */
    @Override
    public int deleteSysAssessmentPlanByPlanId(Long planId)
    {
        return sysAssessmentPlanMapper.deleteSysAssessmentPlanByPlanId(planId);
    }
}