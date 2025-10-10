package com.ruoyi.saas.security.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ITenantUserService;

/**
 * 租户用户认证服务实现
 * 直接实现UserDetailsService接口，提供租户感知的用户验证能力
 */
@Service("tenantUserDetailsService")
@Lazy
public class TenantUserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(TenantUserDetailsServiceImpl.class);

    @Autowired
    private ITenantUserService tenantUserService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 获取当前租户ID
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        log.info("租户登录验证，租户ID: {}, 用户名: {}", tenantId, username);
        
        try {
            // 通过ITenantUserService加载用户信息，该服务已处理租户关联逻辑
            LoginUser loginUser = tenantUserService.loadUserByUsernameAndTenantId(username, tenantId);
            if (loginUser == null) {
                log.info("登录用户：{} 不存在或不属于当前租户.", username);
                throw new UsernameNotFoundException("用户不存在或不属于当前租户: " + username);
            }
            
            // 确保租户ID已设置（使用反射兼容不同类型的setTenantId方法）
            setTenantIdToLoginUser(loginUser, tenantId);
            return loginUser;
        } catch (ServiceException e) {
            // 捕获并重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("用户登录验证失败: {}", e.getMessage());
            throw new UsernameNotFoundException("用户验证失败", e);
        }
    }
    
    /**
     * 使用反射设置租户ID到LoginUser对象，兼容不同类型的setTenantId方法
     */
    private void setTenantIdToLoginUser(LoginUser loginUser, String tenantId) {
        try {
            // 尝试调用setTenantId(String)
            try {
                loginUser.getClass().getMethod("setTenantId", String.class).invoke(loginUser, tenantId);
                return;
            } catch (NoSuchMethodException e) {
                // 如果没有String参数的方法，尝试Long参数的方法
                try {
                    loginUser.getClass().getMethod("setTenantId", Long.class).invoke(loginUser, Long.parseLong(tenantId));
                    return;
                } catch (NumberFormatException | NoSuchMethodException ex) {
                    // 忽略异常，继续尝试
                }
            }
            // 如果都失败了，尝试设置tenantId字段
            try {
                java.lang.reflect.Field field = loginUser.getClass().getDeclaredField("tenantId");
                field.setAccessible(true);
                if (field.getType().equals(Long.class) || field.getType().equals(long.class)) {
                    try {
                        field.set(loginUser, Long.parseLong(tenantId));
                    } catch (NumberFormatException e) {
                        field.set(loginUser, 0L);
                    }
                } else {
                    field.set(loginUser, tenantId);
                }
            } catch (NoSuchFieldException e) {
                log.warn("无法设置租户ID到LoginUser对象，LoginUser类缺少tenantId字段或setter方法");
            }
        } catch (ServiceException e) {
            // 捕获并重新抛出业务异常
            throw e;
        } catch (Exception e) {
            log.error("用户登录验证失败: {}", e.getMessage());
            throw new UsernameNotFoundException("用户验证失败", e);
        }
    }
}