package com.ruoyi.saas.mapper;

import org.apache.ibatis.annotations.Param;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.saas.domain.SaasTenantUser;

/**
 * 租户用户关联数据访问层
 * 提供租户与用户关联的数据库操作
 * 
 * @author ruoyi
 */
public interface TenantUserMapper {
    
    /**
     * 根据用户ID查询租户用户关联
     * 
     * @param userId 用户ID
     * @return 租户用户关联
     */
    public SaasTenantUser selectByUserId(Long userId);
    
    /**
     * 根据用户ID查询租户ID
     * 
     * @param userId 用户ID
     * @return 租户ID
     */
    public String getTenantIdByUserId(Long userId);
    
    /**
     * 根据租户ID和用户ID查询用户信息
     * 
     * @param userName 用户名
     * @param tenantId 租户ID
     * @return 用户信息
     */
    public SysUser selectUserByUserNameAndTenantId(@Param("userName") String userName, @Param("tenantId") String tenantId);
    
    /**
     * 根据手机号和租户ID查询用户信息
     * 
     * @param phonenumber 手机号
     * @param tenantId 租户ID
     * @return 用户信息
     */
    public SysUser selectUserByPhoneNumberAndTenantId(@Param("phonenumber") String phonenumber, @Param("tenantId") String tenantId);
    
    /**
     * 根据邮箱和租户ID查询用户信息
     * 
     * @param email 邮箱
     * @param tenantId 租户ID
     * @return 用户信息
     */
    public SysUser selectUserByEmailAndTenantId(@Param("email") String email, @Param("tenantId") String tenantId);
    
    /**
     * 查询用户ID是否已关联租户
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int existsByUserId(Long userId);
    
    /**
     * 根据租户ID查询用户数量
     * 
     * @param tenantId 租户ID
     * @return 用户数量
     */
    public int countUsersByTenantId(String tenantId);
    
    /**
     * 新增租户用户关联
     * 
     * @param tenantUser 租户用户关联
     * @return 结果
     */
    public int insert(SaasTenantUser tenantUser);
    
    /**
     * 删除租户用户关联
     * 
     * @param userId 用户ID
     * @return 结果
     */
    public int deleteByUserId(Long userId);
    
    /**
     * 删除租户的所有用户关联
     * 
     * @param tenantId 租户ID
     * @return 结果
     */
    public int deleteByTenantId(String tenantId);
}