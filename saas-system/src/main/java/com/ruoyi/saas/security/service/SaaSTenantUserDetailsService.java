package com.ruoyi.saas.security.service;

import java.util.HashSet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.exception.user.UserNotExistsException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.service.ITenantUserService;

/**
 * 租户用户详情服务
 * 提供根据邮箱查询用户和构建登录用户的功能
 */
//@Service
public class SaaSTenantUserDetailsService implements UserDetailsService {


    @Autowired
    private ITenantUserService tenantUserService;

    /**
     * 根据邮箱查询用户
     * 
     * @param email 邮箱地址
     * @return 用户信息
     */
    public SysUser getUserByEmail(String email) {
        if (StringUtils.isNull(email)) {
            return null;
        }
        // 调用租户用户服务根据邮箱查询用户
        // 使用null作为租户ID（临时方案，实际应该从上下文获取当前租户ID）
        return tenantUserService.selectUserByEmailAndTenantId(email, null);
    }

    /**
     * 根据邮箱构建登录用户
     * 
     * @param email 邮箱地址
     * @return 登录用户信息
     */
    public LoginUser buildLoginUserByEmail(String email) {
        // 根据邮箱查询用户
        SysUser user = getUserByEmail(email);
        if (StringUtils.isNull(user)) {
            throw new UserNotExistsException();
        } else if (UserStatus.DELETED.getCode().equals(user.getDelFlag())) {
            throw new ServiceException("对不起，您的账号已被删除");
        } else if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
            throw new ServiceException("对不起，您的账号已被禁用");
        }

        // 构建登录用户（暂时不设置权限，后续可以从租户服务获取）
        LoginUser loginUser = new LoginUser(user, new HashSet<>());
        
        // 由于LoginUser类没有tenantId属性，这里暂时不设置租户ID
        // 后续可以考虑扩展LoginUser类或使用其他方式存储租户信息
        // String tenantId = getTenantIdByUser(user);
        // if (StringUtils.isNotEmpty(tenantId)) {
        //     // 需要扩展LoginUser类添加setTenantId方法
        // }
        
        return loginUser;
    }

    // getTenantIdByUser方法已删除，未被使用

    /**
     * 根据用户名加载用户信息
     * 
     * @param username 用户名
     * @return 用户详情
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 判断是否为邮箱登录
        if (username.contains("@")) {
            return buildLoginUserByEmail(username);
        }
        
        // 普通用户名登录
        // 使用null作为租户ID（临时方案，实际应该从上下文获取当前租户ID）
        SysUser user = tenantUserService.selectUserByUserNameAndTenantId(username, null);
        if (StringUtils.isNull(user)) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        
        // 返回登录用户（暂时不设置权限）
        return new LoginUser(user, new HashSet<>());
    }
}