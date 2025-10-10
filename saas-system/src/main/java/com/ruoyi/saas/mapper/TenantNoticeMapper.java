package com.ruoyi.saas.mapper;

import com.ruoyi.saas.domain.TenantNoticeDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 租户公告Mapper接口
 * 定义租户特定的公告数据库操作
 * 
 * @author ruoyi
 */
public interface TenantNoticeMapper {
    
    /**
     * 查询租户可见的公告列表
     * 
     * @param notice 公告信息
     * @return 公告列表
     */
    List<TenantNoticeDTO> selectTenantNoticeList(TenantNoticeDTO notice);
    
    /**
     * 统计当前租户的有效公告数量
     * 
     * @param tenantId 租户ID
     * @return 有效公告数量
     */
    int countCurrentTenantActiveNotices(@Param("tenantId") Long tenantId);
    
    /**
     * 根据租户ID删除公告
     * 
     * @param tenantId 租户ID
     * @return 结果
     */
    int deleteNoticeByTenant(@Param("tenantId") Long tenantId);
    
    /**
     * 根据租户ID更新公告
     * 
     * @param notice 公告
     * @param tenantId 租户ID
     * @return 结果
     */
    int updateNoticeByTenant(@Param("notice") TenantNoticeDTO notice, @Param("tenantId") Long tenantId);
    
    /**
     * 批量设置公告为已读
     * 
     * @param tenantId 租户ID
     * @return 结果
     */
    int updateAllNoticesReadByTenant(@Param("tenantId") Long tenantId);
}