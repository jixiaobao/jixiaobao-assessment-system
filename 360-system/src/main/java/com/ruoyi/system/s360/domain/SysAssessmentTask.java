package com.ruoyi.system.s360.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.Date;

/**
 * 360度绩效考评任务对象 sys_assessment_task
 * 
 * @author ruoyi
 * @date 2023-08-22
 */
public class SysAssessmentTask extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 任务ID */
    private Long taskId;

    /** 任务名称 */
    @Excel(name = "任务名称")
    private String taskName;

    /** 所属方案ID */
    @Excel(name = "所属方案ID")
    private Long planId;

    /** 评估者ID */
    @Excel(name = "评估者ID")
    private Long assessorId;

    /** 被评估者ID */
    @Excel(name = "被评估者ID")
    private Long assesseeId;

    /** 模板ID */
    @Excel(name = "模板ID")
    private Long templateId;

    /** 评估类型（1：自评，2：上级评，3：同级评，4：下级评，5：客户评） */
    @Excel(name = "评估类型", readConverterExp = "1=自评,2=上级评,3=同级评,4=下级评,5=客户评")
    private String assessType;

    /** 任务状态（0未开始 1进行中 2已完成 3已过期） */
    @Excel(name = "任务状态", readConverterExp = "0=未开始,1=进行中,2=已完成,3=已过期")
    private String taskStatus;

    /** 得分 */
    @Excel(name = "得分")
    private Double score;

    /** 创建者 */
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /** 更新者 */
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 备注 */
    private String remark;

    public void setTaskId(Long taskId)
    {
        this.taskId = taskId;
    }

    public Long getTaskId()
    {
        return taskId;
    }
    public void setTaskName(String taskName)
    {
        this.taskName = taskName;
    }

    public String getTaskName()
    {
        return taskName;
    }
    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public Long getPlanId()
    {
        return planId;
    }
    public void setAssessorId(Long assessorId)
    {
        this.assessorId = assessorId;
    }

    public Long getAssessorId()
    {
        return assessorId;
    }
    public void setAssesseeId(Long assesseeId)
    {
        this.assesseeId = assesseeId;
    }

    public Long getAssesseeId()
    {
        return assesseeId;
    }
    public void setTemplateId(Long templateId)
    {
        this.templateId = templateId;
    }

    public Long getTemplateId()
    {
        return templateId;
    }
    public void setAssessType(String assessType)
    {
        this.assessType = assessType;
    }

    public String getAssessType()
    {
        return assessType;
    }
    public void setTaskStatus(String taskStatus)
    {
        this.taskStatus = taskStatus;
    }

    public String getTaskStatus()
    {
        return taskStatus;
    }
    public void setScore(Double score)
    {
        this.score = score;
    }

    public Double getScore()
    {
        return score;
    }

    @Override
    public String getCreateBy()
    {
        return createBy;
    }

    @Override
    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Override
    public Date getCreateTime()
    {
        return createTime;
    }

    @Override
    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    @Override
    public String getUpdateBy()
    {
        return updateBy;
    }

    @Override
    public void setUpdateBy(String updateBy)
    {
        this.updateBy = updateBy;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Override
    public Date getUpdateTime()
    {
        return updateTime;
    }

    @Override
    public void setUpdateTime(Date updateTime)
    {
        this.updateTime = updateTime;
    }

    @Override
    public String getRemark()
    {
        return remark;
    }

    @Override
    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("taskId", getTaskId())
            .append("taskName", getTaskName())
            .append("planId", getPlanId())
            .append("assessorId", getAssessorId())
            .append("assesseeId", getAssesseeId())
            .append("templateId", getTemplateId())
            .append("assessType", getAssessType())
            .append("taskStatus", getTaskStatus())
            .append("score", getScore())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}