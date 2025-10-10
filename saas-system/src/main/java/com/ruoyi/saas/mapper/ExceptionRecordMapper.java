package com.ruoyi.saas.mapper;

import com.ruoyi.saas.domain.ExceptionRecord;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 异常记录Mapper接口
 */
public interface ExceptionRecordMapper {
    /**
     * 新增异常记录
     * @param record 异常记录
     * @return 结果
     */
    int insertExceptionRecord(ExceptionRecord record);

    /**
     * 查询异常记录
     * @param id 主键ID
     * @return 异常记录
     */
    ExceptionRecord selectExceptionRecordById(Long id);

    /**
     * 查询异常记录列表
     * @param record 查询条件
     * @return 异常记录列表
     */
    List<ExceptionRecord> selectExceptionRecordList(ExceptionRecord record);

    /**
     * 更新异常记录
     * @param record 异常记录
     * @return 结果
     */
    int updateExceptionRecord(ExceptionRecord record);

    /**
     * 删除异常记录
     * @param id 主键ID
     * @return 结果
     */
    int deleteExceptionRecordById(Long id);

    /**
     * 批量删除异常记录
     * @param ids ID列表
     * @return 结果
     */
    int deleteExceptionRecordByIds(Long[] ids);

    /**
     * 获取异常统计数据
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    Map<String, Object> selectExceptionStatistics(String tenantId, Date startTime, Date endTime);

    /**
     * 获取异常趋势数据
     * @param tenantId 租户ID
     * @param days 统计天数
     * @return 趋势数据
     */
    List<Map<String, Object>> selectExceptionTrend(String tenantId, int days);

    /**
     * 清理过期的异常记录
     * @param expireTime 过期时间
     * @return 影响行数
     */
    int deleteOldExceptionRecords(Date expireTime);

    /**
     * 获取异常类型分布
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 类型分布
     */
    List<Map<String, Object>> selectExceptionTypeDistribution(String tenantId, Date startTime, Date endTime);
}