package com.ruoyi.system.s360.mapper;

import java.util.List;
import com.ruoyi.system.s360.domain.SysAssessmentTemplate;

/**
 * 360度绩效考评问卷模板Mapper接口
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
public interface SysAssessmentTemplateMapper 
{
    /**
     * 查询360度绩效考评问卷模板
     * 
     * @param templateId 360度绩效考评问卷模板主键
     * @return 360度绩效考评问卷模板
     */
    public SysAssessmentTemplate selectSysAssessmentTemplateByTemplateId(Long templateId);

    /**
     * 查询360度绩效考评问卷模板列表
     * 
     * @param sysAssessmentTemplate 360度绩效考评问卷模板
     * @return 360度绩效考评问卷模板集合
     */
    public List<SysAssessmentTemplate> selectSysAssessmentTemplateList(SysAssessmentTemplate sysAssessmentTemplate);

    /**
     * 新增360度绩效考评问卷模板
     * 
     * @param sysAssessmentTemplate 360度绩效考评问卷模板
     * @return 结果
     */
    public int insertSysAssessmentTemplate(SysAssessmentTemplate sysAssessmentTemplate);

    /**
     * 修改360度绩效考评问卷模板
     * 
     * @param sysAssessmentTemplate 360度绩效考评问卷模板
     * @return 结果
     */
    public int updateSysAssessmentTemplate(SysAssessmentTemplate sysAssessmentTemplate);

    /**
     * 删除360度绩效考评问卷模板
     * 
     * @param templateId 360度绩效考评问卷模板主键
     * @return 结果
     */
    public int deleteSysAssessmentTemplateByTemplateId(Long templateId);

    /**
     * 批量删除360度绩效考评问卷模板
     * 
     * @param templateIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysAssessmentTemplateByTemplateIds(Long[] templateIds);
}