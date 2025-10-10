package com.ruoyi.saas.service;

/**
 * 租户用户关联服务接口
 * 提供租户和用户之间的关联操作
 *
 * @author ruoyi
 */
public interface TenantUserService {

    /**
     * 根据用户ID获取租户ID
     * 从租户-用户关联表中查询用户所属的租户
     *
     * @param userId 用户ID
     * @return 租户ID，如果用户未关联租户则返回null
     */
    String getTenantIdByUserId(Long userId);

    /**
     * 根据租户ID和用户ID建立关联
     *
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 是否关联成功
     */
    boolean associateUserWithTenant(String tenantId, Long userId, String userType);

    /**
     * 解除用户与租户的关联
     *
     * @param userId 用户ID
     * @return 是否解除成功
     */
    boolean disassociateUserFromTenant(Long userId);
}