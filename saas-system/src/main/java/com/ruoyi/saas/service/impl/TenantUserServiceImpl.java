package com.ruoyi.saas.service.impl;

import com.ruoyi.saas.domain.SaasTenantUser;
import com.ruoyi.saas.mapper.TenantUserMapper;
import com.ruoyi.saas.service.TenantUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * 租户用户关联服务实现类
 * 实现租户和用户之间的关联操作
 *
 * @author ruoyi
 */
@Service
public class TenantUserServiceImpl implements TenantUserService {

    private static final Logger log = LoggerFactory.getLogger(TenantUserServiceImpl.class);

    @Autowired
    private TenantUserMapper tenantUserMapper;

    /**
     * 根据用户ID获取租户ID
     * 从租户-用户关联表中查询用户所属的租户
     *
     * @param userId 用户ID
     * @return 租户ID，如果用户未关联租户则返回null
     */
    @Override
    public String getTenantIdByUserId(Long userId) {
        if (userId == null) {
            log.warn("用户ID为空，无法查询租户信息");
            return null;
        }

        try {
            SaasTenantUser tenantUser = tenantUserMapper.selectByUserId(userId);
            if (tenantUser != null) {
                String tenantId = tenantUser.getTenantId();
                log.debug("用户ID[{}]关联的租户ID: {}", userId, tenantId);
                return tenantId;
            } else {
                log.debug("用户ID[{}]未关联任何租户", userId);
                return null;
            }
        } catch (Exception e) {
            log.error("根据用户ID查询租户信息失败: userId={}", userId, e);
            return null;
        }
    }

    /**
     * 根据租户ID和用户ID建立关联
     *
     * @param tenantId 租户ID
     * @param userId 用户ID
     * @param userType 用户类型
     * @return 是否关联成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean associateUserWithTenant(String tenantId, Long userId, String userType) {
        if (tenantId == null || userId == null) {
            log.warn("租户ID或用户ID为空，无法建立关联");
            return false;
        }

        try {
            // 检查是否已存在关联
            int exists = tenantUserMapper.existsByUserId(userId);
            if (exists > 0) {
                // 如果已存在关联，先删除旧记录
                tenantUserMapper.deleteByUserId(userId);
                log.info("删除用户ID[{}]的旧租户关联", userId);
            }

            // 创建新的关联记录
            SaasTenantUser tenantUser = new SaasTenantUser();
            tenantUser.setTenantId(tenantId);
            tenantUser.setUserId(userId);
            tenantUser.setUserType(userType);
            tenantUser.setJoinTime(new Date());
            // 设置创建信息
            tenantUser.setCreateBy("system"); // 可以根据实际情况设置为当前操作用户
            tenantUser.setCreateTime(new Date());
            tenantUser.setUpdateBy("system");
            tenantUser.setUpdateTime(new Date());

            int result = tenantUserMapper.insert(tenantUser);
            boolean success = result > 0;
            if (success) {
                log.info("成功建立用户ID[{}]与租户ID[{}]的关联，用户类型: {}", userId, tenantId, userType);
            } else {
                log.error("建立用户ID[{}]与租户ID[{}]的关联失败", userId, tenantId);
            }
            return success;
        } catch (Exception e) {
            log.error("建立用户与租户关联失败: tenantId={}, userId={}", tenantId, userId, e);
            return false;
        }
    }

    /**
     * 解除用户与租户的关联
     *
     * @param userId 用户ID
     * @return 是否解除成功
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disassociateUserFromTenant(Long userId) {
        if (userId == null) {
            log.warn("用户ID为空，无法解除关联");
            return false;
        }

        try {
            int result = tenantUserMapper.deleteByUserId(userId);
            boolean success = result > 0;
            if (success) {
                log.info("成功解除用户ID[{}]与租户的关联", userId);
            } else {
                log.info("用户ID[{}]未关联任何租户，无需解除", userId);
            }
            return success;
        } catch (Exception e) {
            log.error("解除用户与租户关联失败: userId={}", userId, e);
            return false;
        }
    }
}