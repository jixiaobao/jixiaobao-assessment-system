package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.SysSaasTrainingRecord;
import java.util.List;

/**
 * SaaS培训记录Service接口
 * 
 * @author ruoyi
 */
public interface ISysSaasTrainingRecordService
{
    /**
     * 根据SaaS培训记录ID获取SaaS培训记录信息
     * 
     * @param id SaaS培训记录ID
     * @return SaaS培训记录信息
     */
    public SysSaasTrainingRecord selectSaasTrainingRecordById(Long id);

    /**
     * 查询SaaS培训记录列表
     * 
     * @param saasTrainingRecord SaaS培训记录
     * @return SaaS培训记录集合
     */
    public List<SysSaasTrainingRecord> selectSaasTrainingRecordList(SysSaasTrainingRecord saasTrainingRecord);

    /**
     * 新增SaaS培训记录
     * 
     * @param saasTrainingRecord SaaS培训记录
     * @return 结果
     */
    public int insertSaasTrainingRecord(SysSaasTrainingRecord saasTrainingRecord);

    /**
     * 修改SaaS培训记录
     * 
     * @param saasTrainingRecord SaaS培训记录
     * @return 结果
     */
    public int updateSaasTrainingRecord(SysSaasTrainingRecord saasTrainingRecord);

    /**
     * 批量删除SaaS培训记录
     * 
     * @param ids 需要删除的SaaS培训记录ID
     * @return 结果
     */
    public int deleteSaasTrainingRecordByIds(Long[] ids);

    /**
     * 删除SaaS培训记录信息
     * 
     * @param id SaaS培训记录ID
     * @return 结果
     */
    public int deleteSaasTrainingRecordById(Long id);
    
    /**
     * 获取所有SaaS培训记录（不做任何过滤）
     * @return SaaS培训记录列表
     */
    public List<SysSaasTrainingRecord> list();
}