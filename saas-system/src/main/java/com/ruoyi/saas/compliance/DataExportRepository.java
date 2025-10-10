package com.ruoyi.saas.compliance;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 数据导出仓库接口
 * 用于管理数据导出任务
 */
@Repository
public interface DataExportRepository extends BaseMapper<ExportTask> {
    
    /**
     * 根据租户ID查询导出任务
     * @param tenantId 租户ID
     * @return 导出任务列表
     */
    List<ExportTask> selectByTenantId(@Param("tenantId") String tenantId);
    
    /**
     * 根据请求ID查询导出任务
     * @param requestId 请求ID
     * @return 导出任务
     */
    ExportTask selectByRequestId(@Param("requestId") String requestId);
    
    /**
     * 根据租户ID和状态查询导出任务
     * @param tenantId 租户ID
     * @param status 状态
     * @return 导出任务列表
     */
    List<ExportTask> selectByTenantIdAndStatus(@Param("tenantId") String tenantId, @Param("status") ExportStatus status);
}