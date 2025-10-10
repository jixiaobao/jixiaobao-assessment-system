package com.ruoyi.system.domain;

import org.apache.ibatis.type.Alias;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 培训记录对象 saas_training_record
 * 
 * @author ruoyi
 */
@Alias("SaasTrainingRecordSystem")
public class SaasTrainingRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 培训名称 */
    @Excel(name = "培训名称")
    private String trainingName;

    /** 培训内容 */
    @Excel(name = "培训内容")
    private String trainingContent;

    /** 培训开始时间 */
    @Excel(name = "培训开始时间")
    private String startTime;

    /** 培训结束时间 */
    @Excel(name = "培训结束时间")
    private String endTime;

    /** 培训讲师 */
    @Excel(name = "培训讲师")
    private String trainer;

    /** 参与人数 */
    @Excel(name = "参与人数")
    private Integer participantCount;

    /** 租户ID */
    private Long tenantId;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }
    public void setTrainingName(String trainingName)
    {
        this.trainingName = trainingName;
    }

    public String getTrainingName()
    {
        return trainingName;
    }
    public void setTrainingContent(String trainingContent)
    {
        this.trainingContent = trainingContent;
    }

    public String getTrainingContent()
    {
        return trainingContent;
    }
    public void setStartTime(String startTime)
    {
        this.startTime = startTime;
    }

    public String getStartTime()
    {
        return startTime;
    }
    public void setEndTime(String endTime)
    {
        this.endTime = endTime;
    }

    public String getEndTime()
    {
        return endTime;
    }
    public void setTrainer(String trainer)
    {
        this.trainer = trainer;
    }

    public String getTrainer()
    {
        return trainer;
    }
    public void setParticipantCount(Integer participantCount)
    {
        this.participantCount = participantCount;
    }

    public Integer getParticipantCount()
    {
        return participantCount;
    }
    public void setTenantId(Long tenantId)
    {
        this.tenantId = tenantId;
    }

    public Long getTenantId()
    {
        return tenantId;
    }
}
