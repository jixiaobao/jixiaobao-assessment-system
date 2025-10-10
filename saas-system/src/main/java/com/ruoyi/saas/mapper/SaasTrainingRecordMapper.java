package com.ruoyi.saas.mapper;

import java.util.List;
import com.ruoyi.saas.domain.SaasTrainingRecord;

/**
 * 培训记录Mapper接口
 * 
 * @author ruoyi
 */
public interface SaasTrainingRecordMapper
{
    /**
     * 查询培训记录
     * 
     * @param id 培训记录主键
     * @return 培训记录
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
     * 删除培训记录
     * 
     * @param id 培训记录主键
     * @return 结果
     */
    public int deleteSaasTrainingRecordById(Long id);

    /**
     * 批量删除培训记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteSaasTrainingRecordByIds(Long[] ids);
    
    // MyBatis-Plus 兼容方法
    public SaasTrainingRecord selectById(Long id);
    public int insert(SaasTrainingRecord saasTrainingRecord);
    public int updateById(SaasTrainingRecord saasTrainingRecord);
    public int deleteById(Long id);
}