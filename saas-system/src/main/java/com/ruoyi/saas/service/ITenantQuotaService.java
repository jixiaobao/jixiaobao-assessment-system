package com.ruoyi.saas.service;

import java.util.List;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.domain.TenantQuota;

/**
 * 租户配额管理服务接口
 */
public interface ITenantQuotaService {
    
    /**
     * 获取租户配额列表
     */
    List<TenantQuota> selectTenantQuotaList(TenantQuota tenantQuota);
    
    /**
     * 获取租户配额分页列表
     */
    TableDataInfo selectTenantQuotaPage(TenantQuota tenantQuota);
    
    /**
     * 根据租户ID获取租户配额
     */
    TenantQuota selectTenantQuotaByTenantId(String tenantId);
    
    /**
     * 根据ID获取租户配额
     */
    TenantQuota selectTenantQuotaById(Long id);
    
    /**
     * 新增租户配额
     */
    int insertTenantQuota(TenantQuota tenantQuota);
    
    /**
     * 修改租户配额
     */
    int updateTenantQuota(TenantQuota tenantQuota);
    
    /**
     * 根据租户ID修改租户配额
     */
    int updateByTenantId(TenantQuota tenantQuota);
    
    /**
     * 删除租户配额
     */
    int deleteTenantQuotaByTenantIds(String[] tenantIds);
    
    /**
     * 判断是否仅启用核心指标
     */
    boolean isCoreMetricsOnly();
}