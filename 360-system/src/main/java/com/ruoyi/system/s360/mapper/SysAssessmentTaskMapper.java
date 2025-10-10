package com.ruoyi.system.s360.mapper;

import java.util.List;
import com.ruoyi.system.s360.domain.SysAssessmentTask;

/**
 * 360度绩效考评任务Mapper接口
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
public interface SysAssessmentTaskMapper 
{
    /**
     * 查询360度绩效考评任务
     * 
     * @param taskId 360度绩效考评任务主键
     * @return 360度绩效考评任务
     */
    public SysAssessmentTask selectSysAssessmentTaskByTaskId(Long taskId);

    /**
     * 查询360度绩效考评任务列表
     * 
     * @param sysAssessmentTask 360度绩效考评任务
     * @return 360度绩效考评任务集合
     */
    public List<SysAssessmentTask> selectSysAssessmentTaskList(SysAssessmentTask sysAssessmentTask);

    /**
     * 新增360度绩效考评任务
     * 
     * @param sysAssessmentTask 360度绩效考评任务
     * @return 结果
     */
    public int insertSysAssessmentTask(SysAssessmentTask sysAssessmentTask);

    /**
     * 修改360度绩效考评任务
     * 
     * @param sysAssessmentTask 360度绩效考评任务
     * @return 结果
     */
    public int updateSysAssessmentTask(SysAssessmentTask sysAssessmentTask);

    /**
     * 删除360度绩效考评任务
     * 
     * @param taskId 360度绩效考评任务主键
     * @return 结果
     */
    public int deleteSysAssessmentTaskByTaskId(Long taskId);

    /**
     * 批量删除360度绩效考评任务
     * 
     * @param taskIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSysAssessmentTaskByTaskIds(Long[] taskIds);
}