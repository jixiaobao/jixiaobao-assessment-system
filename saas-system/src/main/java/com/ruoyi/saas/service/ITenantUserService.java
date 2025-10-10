package com.ruoyi.saas.service;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;

/**
 * 租户用户业务层接口
 * 定义租户用户相关操作
 * 
 * @author ruoyi
 */
public interface ITenantUserService {
    
    /**
     * 根据用户名和租户ID查询用户
     * 
     * @param userName 用户名
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SysUser selectUserByUserNameAndTenantId(String userName, String tenantId);
    
    /**
     * 根据手机号和租户ID查询用户
     * 
     * @param phonenumber 手机号
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SysUser selectUserByPhoneNumberAndTenantId(String phonenumber, String tenantId);
    
    /**
     * 根据邮箱和租户ID查询用户
     * 
     * @param email 邮箱
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    public SysUser selectUserByEmailAndTenantId(String email, String tenantId);
    
    /**
     * 根据租户ID查询用户数量
     * 
     * @param tenantId 租户ID
     * @return 用户数量
     */
    public int countUsersByTenantId(String tenantId);
    
    /**
     * 校验租户下用户名是否唯一
     * 
     * @param user 用户信息
     * @param tenantId 租户ID
     * @return 结果
     */
    public boolean checkUserNameUniqueByTenant(SysUser user, String tenantId);
    
    /**
     * 根据用户名和租户ID加载用户信息
     * 支持用户名、手机号、邮箱多种登录方式
     * 
     * @param username 用户名/手机号/邮箱
     * @param tenantId 租户ID
     * @return 登录用户信息
     */
    public LoginUser loadUserByUsernameAndTenantId(String username, String tenantId);
    
    /**
     * 获取租户ID关联的用户ID
     * 
     * @param userId 用户ID
     * @return 租户ID
     */
    public String getTenantIdByUserId(Long userId);
}