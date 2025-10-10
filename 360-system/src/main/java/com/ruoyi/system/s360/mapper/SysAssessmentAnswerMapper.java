package com.ruoyi.system.s360.mapper;

import java.util.List;
import com.ruoyi.system.s360.domain.SysAssessmentAnswer;

/**
 * 360度绩效考评答案Mapper接口
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
public interface SysAssessmentAnswerMapper 
{
    /**
     * 查询360度绩效考评答案
     * 
     * @param answerId 360度绩效考评答案主键
     * @return 360度绩效考评答案
     */
    public SysAssessmentAnswer selectSysAssessmentAnswerByAnswerId(Long answerId);

    /**
     * 查询360度绩效考评答案列表
     * 
     * @param sysAssessmentAnswer 360度绩效考评答案
     * @return 360度绩效考评答案集合
     */
    public List<SysAssessmentAnswer> selectSysAssessmentAnswerList(SysAssessmentAnswer sysAssessmentAnswer);

    /**
     * 新增360度绩效考评答案
     * 
     * @param sysAssessmentAnswer 360度绩效考评答案
     * @return 结果
     */
    public int insertSysAssessmentAnswer(SysAssessmentAnswer sysAssessmentAnswer);

    /**
     * 修改360度绩效考评答案
     * 
     * @param sysAssessmentAnswer 360度绩效考评答案
     * @return 结果
     */
    public int updateSysAssessmentAnswer(SysAssessmentAnswer sysAssessmentAnswer);

    /**
     * 删除360度绩效考评答案
     * 
     * @param answerId 360度绩效考评答案主键
     * @return 结果
     */
    public int deleteSysAssessmentAnswerByAnswerId(Long answerId);

    /**
     * 批量删除360度绩效考评答案
     * 
     * @param answerIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysAssessmentAnswerByAnswerIds(Long[] answerIds);
}