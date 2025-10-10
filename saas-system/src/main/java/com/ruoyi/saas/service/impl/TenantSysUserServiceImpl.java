package com.ruoyi.saas.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.mapper.TenantUserMapper;
import com.ruoyi.saas.service.ITenantUserService;

/**
 * 租户系统用户业务层实现
 * 实现ITenantUserService接口，提供租户用户相关功能
 * 
 * @author ruoyi
 */
@Service("tenantSysUserService")
public class TenantSysUserServiceImpl implements ITenantUserService {

    private static final Logger log = LoggerFactory.getLogger(TenantSysUserServiceImpl.class);
    
    @Autowired
    private TenantUserMapper tenantUserMapper;
    
    /**
     * 根据用户名和租户ID查询用户
     * 
     * @param userName 用户名
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByUserNameAndTenantId(String userName, String tenantId) {
        // 首先检查租户是否有效
        if (StringUtils.isEmpty(tenantId)) {
            return null;
        }
        
        // 调用租户用户Mapper查询
        return tenantUserMapper.selectUserByUserNameAndTenantId(userName, tenantId);
    }
    
    /**
     * 根据手机号和租户ID查询用户
     * 
     * @param phonenumber 手机号
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByPhoneNumberAndTenantId(String phonenumber, String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return null;
        }
        
        return tenantUserMapper.selectUserByPhoneNumberAndTenantId(phonenumber, tenantId);
    }
    
    /**
     * 根据邮箱和租户ID查询用户
     * 
     * @param email 邮箱
     * @param tenantId 租户ID
     * @return 用户对象信息
     */
    @Override
    public SysUser selectUserByEmailAndTenantId(String email, String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return null;
        }
        
        return tenantUserMapper.selectUserByEmailAndTenantId(email, tenantId);
    }
    
    /**
     * 根据租户ID查询用户数量
     * 
     * @param tenantId 租户ID
     * @return 用户数量
     */
    @Override
    public int countUsersByTenantId(String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return 0;
        }
        
        return tenantUserMapper.countUsersByTenantId(tenantId);
    }
    
    /**
     * 校验租户下用户名是否唯一
     * 
     * @param user 用户信息
     * @param tenantId 租户ID
     * @return 结果
     */
    @Override
    public boolean checkUserNameUniqueByTenant(SysUser user, String tenantId) {
        if (StringUtils.isEmpty(tenantId)) {
            return false;
        }
        
        SysUser info = tenantUserMapper.selectUserByUserNameAndTenantId(user.getUserName(), tenantId);
        if (StringUtils.isNotNull(info)) {
            // 如果存在用户且不是当前编辑的用户，则用户名不唯一
            if (!info.getUserId().equals(user.getUserId())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public LoginUser loadUserByUsernameAndTenantId(String username, String tenantId) {
        if (StringUtils.isEmpty(username) || StringUtils.isEmpty(tenantId)) {
            return null;
        }
        
        SysUser user = null;
        
        // 根据输入格式判断登录方式
        if (username.matches("^1[3-9]\\d{9}$")) {
            // 手机号登录
            user = selectUserByPhoneNumberAndTenantId(username, tenantId);
        } else if (username.matches("^[\\w.-]+@[\\w.-]+\\.\\w+$") ) {
            // 邮箱登录
            user = selectUserByEmailAndTenantId(username, tenantId);
        } else {
            // 用户名登录
            user = selectUserByUserNameAndTenantId(username, tenantId);
        }
        
        // 验证用户是否存在及状态
        if (StringUtils.isNull(user)) {
            log.info("登录用户：{} 在租户 {} 中不存在.", username, tenantId);
            return null;
        }
        else if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            log.info("登录用户：{} 已被删除.", username);
            throw new ServiceException("user.password.delete");
        }
        else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            log.info("登录用户：{} 已被停用.", username);
            throw new ServiceException("user.blocked");
        }
        
        // 调用父类方法创建LoginUser对象
        // SysUserServiceImpl应该有创建LoginUser的方法
        LoginUser loginUser = createLoginUser(user);
        if (loginUser != null) {
            // 设置租户ID（兼容Long类型）
            setTenantIdToLoginUser(loginUser, tenantId);
        }
        
        return loginUser;
    }
    
    /**
     * 创建登录用户对象
     * 提供基础实现
     */
    private LoginUser createLoginUser(SysUser user) {
        // 基础实现：创建LoginUser并设置基本属性
        LoginUser loginUser = new LoginUser();
        loginUser.setUser(user);
        return loginUser;
    }
    
    @Override
    public String getTenantIdByUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        return tenantUserMapper.getTenantIdByUserId(userId);
    }
    
    /**
     * 设置租户ID到LoginUser对象
     * 
     * @param loginUser LoginUser对象
     * @param tenantId 租户ID
     */
    private void setTenantIdToLoginUser(Object loginUser, Object tenantId) {
        try {
            // 使用反射设置租户ID
            java.lang.reflect.Field tenantIdField = loginUser.getClass().getDeclaredField("tenantId");
            tenantIdField.setAccessible(true);
            
            // 根据字段类型设置值
            Class<?> fieldType = tenantIdField.getType();
            if (fieldType == Long.class || fieldType == long.class) {
                tenantIdField.set(loginUser, Long.valueOf(tenantId.toString()));
            } else if (fieldType == String.class) {
                tenantIdField.set(loginUser, tenantId.toString());
            }
        } catch (Exception e) {
            // 忽略反射异常
        }
    }
}