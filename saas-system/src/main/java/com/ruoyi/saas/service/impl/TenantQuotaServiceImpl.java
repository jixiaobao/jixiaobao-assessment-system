package com.ruoyi.saas.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.PageUtils;
import com.ruoyi.saas.config.ResourceQuotaProperties;
import com.ruoyi.saas.domain.TenantQuota;
import com.ruoyi.saas.mapper.TenantQuotaMapper;
import com.ruoyi.saas.service.ITenantQuotaService;

/**
 * 租户配额管理服务实现 - 轻量级设计，支持按需功能
 */
@Service
public class TenantQuotaServiceImpl implements ITenantQuotaService {
    
    @Autowired
    private TenantQuotaMapper tenantQuotaMapper;
    
    @Autowired
    private ResourceQuotaProperties properties;
    
    /**
     * 获取租户配额列表
     */
    @Override
    public List<TenantQuota> selectTenantQuotaList(TenantQuota tenantQuota) {
        return tenantQuotaMapper.selectTenantQuotaList(tenantQuota);
    }
    
    /**
     * 获取租户配额分页列表
     */
    @Override
    public TableDataInfo selectTenantQuotaPage(TenantQuota tenantQuota) {
        // 设置分页参数
        PageUtils.startPage();
        // 查询数据
        List<TenantQuota> list = tenantQuotaMapper.selectTenantQuotaList(tenantQuota);
        // 构建分页数据
        PageInfo<TenantQuota> pageInfo = new PageInfo<>(list);
        return new TableDataInfo(list, pageInfo.getTotal());
    }
    
    /**
     * 根据租户ID获取租户配额
     */
    @Override
    public TenantQuota selectTenantQuotaByTenantId(String tenantId) {
        return tenantQuotaMapper.selectByTenantId(tenantId);
    }
    
    @Override
    public TenantQuota selectTenantQuotaById(Long id) {
        return tenantQuotaMapper.selectById(id);
    }
    
    /**
     * 新增租户配额
     */
    @Override
    public int insertTenantQuota(TenantQuota tenantQuota) {
        // 设置默认值
        setDefaultValues(tenantQuota);
        return tenantQuotaMapper.insert(tenantQuota);
    }
    
    /**
     * 修改租户配额
     */
    @Override
    public int updateTenantQuota(TenantQuota tenantQuota) {
        return tenantQuotaMapper.updateById(tenantQuota);
    }
    
    /**
     * 根据租户ID修改租户配额
     */
    @Override
    public int updateByTenantId(TenantQuota tenantQuota) {
        return tenantQuotaMapper.updateByTenantId(tenantQuota);
    }
    
    /**
     * 删除租户配额
     */
    @Override
    public int deleteTenantQuotaByTenantIds(String[] tenantIds) {
        return tenantQuotaMapper.deleteByTenantIds(tenantIds);
    }
    
    /**
     * 判断是否仅启用核心指标
     */
    @Override
    public boolean isCoreMetricsOnly() {
        return properties.isCoreMetricsOnly();
    }
    
    /**
     * 设置默认值
     */
    private void setDefaultValues(TenantQuota tenantQuota) {
        // 如果未设置启用状态，默认为启用
        if (tenantQuota.getIsEnabled() == null) {
            tenantQuota.setIsEnabled(true);
        }
        
        // 使用配置中的默认值
        ResourceQuotaProperties.DefaultQuotas defaults = properties.getDefaultQuotas();
        
        // 根据是否仅启用核心指标设置默认值
        if (properties.isCoreMetricsOnly()) {
            // 核心模式：仅设置核心指标，其他设为无限制
            if (tenantQuota.getDailyApiQuota() == null) {
                tenantQuota.setDailyApiQuota(defaults.apiCalls);
            }
            if (tenantQuota.getConcurrentUserQuota() == null) {
                tenantQuota.setConcurrentUserQuota(defaults.concurrentUsers);
            }
            // 扩展指标设为无限制
            tenantQuota.setCpuQuota(Integer.MAX_VALUE);
            tenantQuota.setMemoryQuota(Integer.MAX_VALUE);
            tenantQuota.setStorageQuota(Integer.MAX_VALUE);
            tenantQuota.setDataRecordsQuota(Integer.MAX_VALUE);
            tenantQuota.setAttachmentQuota(Integer.MAX_VALUE);
        } else {
            // 完整模式：设置所有指标的默认值（如果未指定）
            if (tenantQuota.getCpuQuota() == null) {
                tenantQuota.setCpuQuota(defaults.cpuUsage);
            }
            if (tenantQuota.getMemoryQuota() == null) {
                tenantQuota.setMemoryQuota(defaults.memoryUsage);
            }
            if (tenantQuota.getStorageQuota() == null) {
                tenantQuota.setStorageQuota(defaults.storageUsage);
            }
            if (tenantQuota.getDailyApiQuota() == null) {
                tenantQuota.setDailyApiQuota(defaults.apiCalls);
            }
            if (tenantQuota.getConcurrentUserQuota() == null) {
                tenantQuota.setConcurrentUserQuota(defaults.concurrentUsers);
            }
            if (tenantQuota.getDataRecordsQuota() == null) {
                tenantQuota.setDataRecordsQuota(Integer.MAX_VALUE);
            }
            if (tenantQuota.getAttachmentQuota() == null) {
                tenantQuota.setAttachmentQuota(Integer.MAX_VALUE);
            }
        }
    }
}