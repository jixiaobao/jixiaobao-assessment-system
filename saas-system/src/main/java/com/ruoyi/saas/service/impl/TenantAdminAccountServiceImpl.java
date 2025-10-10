package com.ruoyi.saas.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.reflect.ReflectUtils;
import com.ruoyi.saas.service.TenantAdminAccountService;

/**
 * 租户管理员账户服务实现
 * 
 * @author ruoyi
 */
@Service
public class TenantAdminAccountServiceImpl implements TenantAdminAccountService {
    
    private static final Logger log = LoggerFactory.getLogger(TenantAdminAccountServiceImpl.class);
    
    // 租户管理员角色标识
    private static final String TENANT_ADMIN_ROLE_KEY = "tenant_admin";
    
    @Override
    public void createTenantAdmin(String tenantId, String username, String password, String email, String phone) {
        log.info("创建租户管理员账户，租户ID: {}, 用户名: {}, 邮箱: {}, 手机号: {}", 
            tenantId, username, email, phone);
        
        try {
            // 1. 加密密码
            String encryptedPassword = encryptPassword(password);
            
            // 2. 创建用户记录
            SysUser user = new SysUser();
            user.setUserName(username);
            user.setNickName(username);
            user.setPassword(encryptedPassword);
            user.setEmail(email);
            user.setPhonenumber(phone);
            // 使用ReflectUtils设置租户ID，避免直接依赖SysUser类的具体实现
            ReflectUtils.invokeMethodByName(user, "setTenantId", new Object[] { tenantId });
            user.setStatus("0"); // 启用状态
            user.setDelFlag("0"); // 未删除
            
            // 获取用户服务并保存用户
            Object userService = SpringUtils.getBean("sysUserService");
            boolean saved = ReflectUtils.invokeMethodByName(userService, "insertUser", new Object[] { user });
            
            if (saved) {
                log.info("租户管理员用户创建成功，用户ID: {}, 租户ID: {}", user.getUserId(), tenantId);
                
                // 3. 分配管理员角色权限
                assignAdminRole(user.getUserId());
            } else {
                log.error("租户管理员用户创建失败，租户ID: {}, 用户名: {}", tenantId, username);
                throw new RuntimeException("租户管理员用户创建失败");
            }
        } catch (Exception e) {
            log.error("创建租户管理员账户过程中发生异常: {}", e.getMessage());
            throw new RuntimeException("创建租户管理员账户失败: " + e.getMessage());
        }
    }
    
    /**
     * 加密密码
     */
    private String encryptPassword(String password) {
        try {
            // 使用系统安全工具类加密密码
            return SecurityUtils.encryptPassword(password);
        } catch (Exception e) {
            log.error("密码加密失败: {}", e.getMessage());
            throw new RuntimeException("密码加密失败", e);
        }
    }
    
    /**
     * 为用户分配管理员角色
     */
    private void assignAdminRole(Long userId) {
        try {
            // 获取角色服务
            Object roleService = SpringUtils.getBean("sysRoleService");
            
            // 根据角色标识获取角色ID
            Long roleId = ReflectUtils.invokeMethodByName(roleService, "selectRoleByRoleKey", new Object[] { TENANT_ADMIN_ROLE_KEY });
            
            if (roleId != null) {
                // 为用户分配角色
                ReflectUtils.invokeMethodByName(roleService, "insertUserRole", new Object[] { userId, roleId });
                log.info("为用户ID: {} 分配租户管理员角色成功", userId);
            } else {
                log.warn("未找到租户管理员角色: {}", TENANT_ADMIN_ROLE_KEY);
                // 如果未找到租户管理员角色，则尝试使用默认管理员角色
                assignDefaultAdminRole(userId);
            }
        } catch (Exception e) {
            log.error("为用户分配管理员角色失败: {}", e.getMessage());
            throw new RuntimeException("角色分配失败", e);
        }
    }
    
    /**
     * 分配默认管理员角色（作为备选）
     */
    private void assignDefaultAdminRole(Long userId) {
        try {
            // 尝试使用默认管理员角色
            final String DEFAULT_ADMIN_ROLE_KEY = "admin";// 获取角色服务
            Object roleService = SpringUtils.getBean("sysRoleService");
            Long roleId = ReflectUtils.invokeMethodByName(roleService, "selectRoleByRoleKey", new Object[] { DEFAULT_ADMIN_ROLE_KEY });
            
            if (roleId != null) {
                ReflectUtils.invokeMethodByName(roleService, "insertUserRole", new Object[] { userId, roleId });
                log.info("为用户ID: {} 分配默认管理员角色成功", userId);
            } else {
                log.error("未找到任何管理员角色");
            }
        } catch (Exception e) {
            log.error("分配默认管理员角色失败: {}", e.getMessage());
        }
    }
    
    @Override
    public void resetAdminPassword(String tenantId, String username, String newPassword) {
        log.info("重置租户管理员密码，租户ID: {}, 用户名: {}", tenantId, username);
        
        try {
            // 获取用户服务
            Object userService = SpringUtils.getBean("sysUserService");
            
            // 根据租户ID和用户名查询用户
            SysUser existingUser = ReflectUtils.invokeMethodByName(userService, "selectUserByUserNameAndTenantId", new Object[] { username, tenantId });
            
            if (existingUser != null) {
                // 1. 加密新密码
                String encryptedPassword = encryptPassword(newPassword);
                
                // 2. 更新用户密码
                existingUser.setPassword(encryptedPassword);
                
                // 3. 保存更新后的用户信息
                boolean updated = ReflectUtils.invokeMethodByName(userService, "updateUserProfile", new Object[] { existingUser });
                
                if (updated) {
                    log.info("租户管理员密码重置成功，用户ID: {}, 租户ID: {}", existingUser.getUserId(), tenantId);
                } else {
                    log.error("租户管理员密码重置失败，租户ID: {}, 用户名: {}", tenantId, username);
                    throw new RuntimeException("租户管理员密码重置失败");
                }
            } else {
                log.error("未找到租户管理员用户，租户ID: {}, 用户名: {}", tenantId, username);
                throw new RuntimeException("租户管理员用户不存在");
            }
        } catch (Exception e) {
            log.error("重置租户管理员密码过程中发生异常: {}", e.getMessage());
            throw new RuntimeException("重置租户管理员密码失败: " + e.getMessage());
        }
    }
}