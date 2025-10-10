package com.ruoyi.saas.audit;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计日志仓库接口
 * 提供对审计日志的CRUD操作
 */
@Repository
public interface AuditLogRepository extends BaseMapper<AuditLog> {
    
    /**
     * 根据租户ID查询审计日志
     * @param tenantId 租户ID
     * @return 审计日志列表
     */
    List<AuditLog> selectByTenantId(@Param("tenantId") String tenantId);
    
    /**
     * 根据租户ID和资源类型查询审计日志
     * @param tenantId 租户ID
     * @param resourceType 资源类型
     * @return 审计日志列表
     */
    List<AuditLog> selectByTenantIdAndResourceType(@Param("tenantId") String tenantId, @Param("resourceType") String resourceType);
    
    /**
     * 根据租户ID和时间范围查询审计日志
     * @param tenantId 租户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 审计日志列表
     */
    List<AuditLog> selectByTenantIdAndTimestampBetween(@Param("tenantId") String tenantId, 
                                                   @Param("startTime") LocalDateTime startTime, 
                                                   @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据租户ID和用户ID查询审计日志
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @return 审计日志列表
     */
    List<AuditLog> selectByTenantIdAndUserId(@Param("tenantId") String tenantId, @Param("userId") String userId);
}