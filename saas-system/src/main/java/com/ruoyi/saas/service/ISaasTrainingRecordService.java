package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.SaasTrainingRecord;
import java.util.List;

/**
 * 培训记录Service接口
 * 
 * @author ruoyi
 */
public interface ISaasTrainingRecordService
{
    /**
     * 根据培训记录ID获取培训记录信息
     * 
     * @param id 培训记录ID
     * @return 培训记录信息
     */
    public SaasTrainingRecord selectSaasTrainingRecordById(Long id);

    /**
     * 查询培训记录列表
     * 
     * @param saasTrainingRecord 培训记录
     * @return 培训记录集合
     */
    public List<SaasTrainingRecord> selectSaasTrainingRecordList(SaasTrainingRecord saasTrainingRecord);

    /**
     * 新增培训记录
     * 
     * @param saasTrainingRecord 培训记录
     * @return 结果
     */
    public int insertSaasTrainingRecord(SaasTrainingRecord saasTrainingRecord);

    /**
     * 修改培训记录
     * 
     * @param saasTrainingRecord 培训记录
     * @return 结果
     */
    public int updateSaasTrainingRecord(SaasTrainingRecord saasTrainingRecord);

    /**
     * 批量删除培训记录
     * 
     * @param ids 需要删除的培训记录ID
     * @return 结果
     */
    public int deleteSaasTrainingRecordByIds(Long[] ids);

    /**
     * 删除培训记录信息
     * 
     * @param id 培训记录ID
     * @return 结果
     */
    public int deleteSaasTrainingRecordById(Long id);
    
    /**
     * 获取所有培训记录（不做任何过滤）
     * @return 培训记录列表
     */
    public List<SaasTrainingRecord> list();
}