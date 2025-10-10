package com.ruoyi.system.s360.mapper;

import java.util.List;
import com.ruoyi.system.s360.domain.SysAssessmentPlan;

/**
 * 360度绩效考评方案Mapper接口
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
public interface SysAssessmentPlanMapper 
{
    /**
     * 查询360度绩效考评方案
     * 
     * @param planId 360度绩效考评方案主键
     * @return 360度绩效考评方案
     */
    public SysAssessmentPlan selectSysAssessmentPlanByPlanId(Long planId);

    /**
     * 查询360度绩效考评方案列表
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 360度绩效考评方案集合
     */
    public List<SysAssessmentPlan> selectSysAssessmentPlanList(SysAssessmentPlan sysAssessmentPlan);

    /**
     * 新增360度绩效考评方案
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 结果
     */
    public int insertSysAssessmentPlan(SysAssessmentPlan sysAssessmentPlan);

    /**
     * 修改360度绩效考评方案
     * 
     * @param sysAssessmentPlan 360度绩效考评方案
     * @return 结果
     */
    public int updateSysAssessmentPlan(SysAssessmentPlan sysAssessmentPlan);

    /**
     * 删除360度绩效考评方案
     * 
     * @param planId 360度绩效考评方案主键
     * @return 结果
     */
    public int deleteSysAssessmentPlanByPlanId(Long planId);

    /**
     * 批量删除360度绩效考评方案
     * 
     * @param planIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysAssessmentPlanByPlanIds(Long[] planIds);
}