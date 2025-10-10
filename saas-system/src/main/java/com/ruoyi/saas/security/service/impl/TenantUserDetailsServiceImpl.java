package com.ruoyi.saas.security.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
// Service导入已删除，不再使用（@Service注解已注释）
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.saas.service.ITenantUserService;

/**
 * 租户用户详情服务实现
 */
//@Service
public class TenantUserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private ITenantUserService tenantUserService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        try {
            // 这里应该从租户用户服务加载用户信息
            // 由于LoginUser没有setTenantId方法，我们暂时注释掉这行代码
            // 实际实现时可能需要扩展LoginUser类或使用其他方式存储租户信息
            LoginUser loginUser = tenantUserService.loadUserByUsernameAndTenantId(username, null);
            
            if (loginUser == null) {
                throw new UsernameNotFoundException("用户不存在: " + username);
            }
            
            // 注意：LoginUser类没有setTenantId方法，这里不能设置租户ID
            // 可以考虑在后续扩展LoginUser类或使用其他方式存储租户信息
            
            return loginUser;
        } catch (UsernameNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("获取用户信息失败: " + e.getMessage());
        }
    }
}