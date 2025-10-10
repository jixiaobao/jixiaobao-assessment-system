package com.ruoyi.saas.mapper;

import com.ruoyi.saas.domain.SaaSUser;

/**
 * SaaS用户Mapper接口
 */
public interface SaaSUserMapper {

    /**
     * 通过用户名和租户ID查询用户
     * 
     * @param userName 用户名
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SaaSUser selectUserByUserNameAndTenant(String userName, Long tenantId);

    /**
     * 通过手机号和租户ID查询用户
     * 
     * @param phonenumber 手机号
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SaaSUser selectUserByPhonenumberAndTenant(String phonenumber, Long tenantId);

    /**
     * 通过邮箱和租户ID查询用户
     * 
     * @param email 邮箱
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SaaSUser selectUserByEmailAndTenant(String email, Long tenantId);

    /**
     * 通过用户ID和租户ID查询用户
     * 
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SaaSUser selectUserByIdAndTenant(Long userId, Long tenantId);

    /**
     * 新增用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    public int insertUser(SaaSUser user);

    /**
     * 修改用户信息
     * 
     * @param user 用户信息
     * @return 结果
     */
    public int updateUser(SaaSUser user);

    /**
     * 更新用户密码
     * 
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @param password 新密码
     * @return 结果
     */
    public int updateUserPassword(Long userId, Long tenantId, String password);

    /**
     * 删除用户信息
     * 
     * @param userId 用户ID
     * @param tenantId 租户ID
     * @return 结果
     */
    public int deleteUserByIdAndTenant(Long userId, Long tenantId);
}