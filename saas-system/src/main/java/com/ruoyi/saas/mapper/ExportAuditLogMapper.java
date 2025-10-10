package com.ruoyi.saas.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.saas.domain.export.ExportAuditLog;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 导出审计日志Mapper接口
 * 提供审计日志的CRUD操作
 */
@Repository
public interface ExportAuditLogMapper extends BaseMapper<ExportAuditLog> {

    /**
     * 根据租户ID查询导出审计日志
     * @param tenantId 租户ID
     * @return 导出审计日志列表
     */
    List<ExportAuditLog> selectByTenantId(@Param("tenantId") Long tenantId);

    /**
     * 根据用户ID查询导出审计日志
     * @param userId 用户ID
     * @return 导出审计日志列表
     */
    List<ExportAuditLog> selectByUserId(@Param("userId") Long userId);

    /**
     * 根据时间范围查询导出审计日志
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 导出审计日志列表
     */
    List<ExportAuditLog> selectByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                          @Param("endTime") LocalDateTime endTime);

    /**
     * 查询导出统计数据
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据
     */
    List<ExportAuditLog> selectExportStatistics(@Param("tenantId") Long tenantId,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * 清理过期的导出审计日志
     * @param expireTime 过期时间
     * @return 影响行数
     */
    int deleteOldLogs(@Param("expireTime") LocalDateTime expireTime);
}