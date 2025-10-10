package com.ruoyi.saas.service.impl;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.domain.SaaSUser;
import com.ruoyi.saas.mapper.SaaSUserMapper;
import com.ruoyi.saas.service.SaaSUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * SaaS用户服务实现类
 */
@Service
public class SaaSUserServiceImpl implements SaaSUserService {

    @Autowired
    private SaaSUserMapper userMapper;

    @Override
    public boolean checkUserNameUnique(String username) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        // 查询用户名是否存在（区分租户）
        SaaSUser user = userMapper.selectUserByUserNameAndTenant(username, tenantId);
        return user != null;
    }

    @Override
    public boolean checkPhoneUnique(String phone) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        // 查询手机号是否存在（区分租户）
        SaaSUser user = userMapper.selectUserByPhonenumberAndTenant(phone, tenantId);
        return user != null;
    }

    @Override
    public boolean checkEmailUnique(String email) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        // 查询邮箱是否存在（区分租户）
        SaaSUser user = userMapper.selectUserByEmailAndTenant(email, tenantId);
        return user != null;
    }

    @Override
    public boolean insertUser(SaaSUser user) {
        // 设置当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        user.setTenantId(tenantId);
        
        // 设置默认值
        if (StringUtils.isNull(user.getStatus())) {
            user.setStatus("0"); // 0: 正常 1: 停用
        }
        
        // 插入用户
        return userMapper.insertUser(user) > 0;
    }

    @Override
    public SaaSUser selectUserByUserName(String userName) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.selectUserByUserNameAndTenant(userName, tenantId);
    }

    @Override
    public SaaSUser selectUserById(Long userId) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.selectUserByIdAndTenant(userId, tenantId);
    }

    @Override
    public SaaSUser selectUserByPhonenumber(String phonenumber) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.selectUserByPhonenumberAndTenant(phonenumber, tenantId);
    }

    @Override
    public SaaSUser selectUserByEmail(String email) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.selectUserByEmailAndTenant(email, tenantId);
    }

    @Override
    public boolean updateUser(SaaSUser user) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        user.setTenantId(tenantId);
        
        // 更新用户
        return userMapper.updateUser(user) > 0;
    }

    @Override
    public boolean resetUserPwd(Long userId, String password) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.updateUserPassword(userId, tenantId, password) > 0;
    }

    @Override
    public boolean deleteUserById(Long userId) {
        // 获取当前租户ID并转换为Long类型
        Long tenantId = getTenantIdAsLong();
        return userMapper.deleteUserByIdAndTenant(userId, tenantId) > 0;
    }
    
    /**
     * 获取当前租户ID并转换为Long类型
     * 
     * @return Long类型的租户ID
     */
    private Long getTenantIdAsLong() {
        Object tenantIdObj = TenantContextHolder.getTenantId();
        if (tenantIdObj == null) {
            return 0L; // 默认租户ID
        }
        
        if (tenantIdObj instanceof Long) {
            return (Long) tenantIdObj;
        } else if (tenantIdObj instanceof String) {
            try {
                return Long.parseLong((String) tenantIdObj);
            } catch (NumberFormatException e) {
                return 0L; // 解析失败返回默认租户ID
            }
        } else if (tenantIdObj instanceof Number) {
            return ((Number) tenantIdObj).longValue();
        }
        
        return 0L; // 其他类型返回默认租户ID
    }
}