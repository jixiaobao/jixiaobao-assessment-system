package com.ruoyi.saas.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.saas.domain.TenantQuota;

/**
 * 租户配额Mapper接口
 */
public interface TenantQuotaMapper extends BaseMapper<TenantQuota> {
    
    /**
     * 根据租户ID查询配额信息
     * @param tenantId 租户ID
     * @return 租户配额信息
     */
    TenantQuota selectByTenantId(String tenantId);
    
    /**
     * 根据租户ID更新配额信息
     * @param quota 配额信息
     * @return 影响行数
     */
    int updateByTenantId(TenantQuota quota);
    
    /**
     * 查询租户配额列表
     */
    List<TenantQuota> selectTenantQuotaList(TenantQuota tenantQuota);
    
    /**
     * 批量删除租户配额
     */
    int deleteByTenantIds(String[] tenantIds);
    
    /**
     * 新增租户配额
     */
    int insert(TenantQuota tenantQuota);
    
    /**
     * 根据ID更新租户配额
     */
    int updateById(TenantQuota tenantQuota);
    
    /**
     * 根据ID查询租户配额
     * @param id 主键ID
     * @return 租户配额信息
     */
    TenantQuota selectById(Long id);
}