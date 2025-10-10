package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.TenantCreateRequest;
import com.ruoyi.saas.domain.TenantQuery;
import com.ruoyi.saas.domain.TenantVO;
import com.ruoyi.saas.domain.PageResult;
import com.ruoyi.saas.domain.TenantState;

import java.util.Date;

/**
 * 租户服务接口
 * 提供租户相关的业务操作
 */
public interface ITenantService {

    /**
     * 检查租户是否活跃
     * @param tenantId 租户ID
     * @return 租户是否活跃
     */
    boolean isTenantActive(String tenantId);

    /**
     * 获取默认租户ID
     * @return 默认租户ID
     */
    String getDefaultTenantId();
    
    /**
     * 验证租户ID格式是否合法
     * @param tenantId 租户ID
     * @return 是否合法
     */
    boolean isValidTenantId(String tenantId);
    
    /**
     * 创建租户
     * @param request 租户创建请求
     */
    void createTenant(TenantCreateRequest request);
    
    /**
     * 检查邮箱是否已被注册
     * @param email 邮箱地址
     * @return 是否已存在
     */
    boolean existsByEmail(String email);
    
    /**
     * 检查手机号是否已被注册
     * @param phone 手机号码
     * @return 是否已存在
     */
    boolean existsByPhone(String phone);
    
    /**
     * 分页查询租户列表
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<TenantVO> getTenantPage(TenantQuery query);
    
    /**
     * 开通/续期租户服务
     * @param tenantId 租户ID
     * @param expireDate 到期日期
     */
    void activateTenant(String tenantId, Date expireDate);
    
    /**
     * 模拟登录到指定租户
     * @param tenantId 租户ID
     * @return 登录令牌
     */
    String simulateLogin(String tenantId);
    
    /**
     * 删除租户（软删除+数据归档）
     * @param tenantId 租户ID
     */
    void deleteTenant(String tenantId);
    
    /**
     * 获取租户当前状态
     * @param tenantId 租户ID
     * @return 租户状态
     */
    TenantState getCurrentState(String tenantId);
    
    /**
     * 更新租户状态
     * @param tenantId 租户ID
     * @param state 新状态
     */
    void updateState(String tenantId, TenantState state);
    
    /**
     * 检查租户是否已续费
     * @param tenantId 租户ID
     * @return 是否已续费
     */
    boolean hasRenewedSubscription(String tenantId);
    
    /**
     * 激活租户资源
     * @param tenantId 租户ID
     */
    void activateTenantResources(String tenantId);
    
    /**
     * 暂停租户资源
     * @param tenantId 租户ID
     */
    void suspendTenantResources(String tenantId);
    
    /**
     * 处理租户过期
     * @param tenantId 租户ID
     */
    void handleTenantExpiration(String tenantId);
    
    /**
     * 归档租户数据
     * @param tenantId 租户ID
     */
    void archiveTenantData(String tenantId);
}