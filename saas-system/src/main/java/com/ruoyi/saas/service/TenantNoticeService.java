package com.ruoyi.saas.service;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.annotation.TenantDataFilter;
import com.ruoyi.saas.domain.TenantNoticeDTO;

import java.util.List;

/**
 * 租户公告服务接口
 * 非侵入式实现租户公告功能
 * 
 * @author ruoyi
 */
public interface TenantNoticeService {
    
    /**
     * 发送租户公告
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @TenantDataFilter
    int sendTenantNotice(TenantNoticeDTO notice);
    
    /**
     * 发送全局公告（对所有租户可见）
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @TenantDataFilter(ignore = true)
    int sendGlobalNotice(TenantNoticeDTO notice);
    
    /**
     * 查询租户可见的公告列表
     * 
     * @param notice 公告信息
     * @return 公告列表
     */
    @TenantDataFilter
    List<TenantNoticeDTO> selectTenantNotices(TenantNoticeDTO notice);
    
    /**
     * 查询租户可见的公告列表（分页）
     * 
     * @param notice 公告信息
     * @return 公告列表
     */
    @TenantDataFilter
    TableDataInfo selectTenantNoticesPage(TenantNoticeDTO notice);
    
    /**
     * 统计当前租户的未读公告数量
     * 
     * @return 未读公告数量
     */
    @TenantDataFilter
    int countCurrentTenantActiveNotices();
    
    /**
     * 将公告标记为已读
     * 
     * @param noticeId 公告ID
     * @return 结果
     */
    @TenantDataFilter
    int markNoticeAsRead(Long noticeId);
    
    /**
     * 将所有公告标记为已读
     * 
     * @return 结果
     */
    @TenantDataFilter
    int markAllNoticesAsRead();
    
    /**
     * 根据公告ID查询详情
     * 
     * @param noticeId 公告ID
     * @return 公告信息
     */
    @TenantDataFilter
    TenantNoticeDTO selectNoticeById(Long noticeId);
    
    /**
     * 新增公告
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @TenantDataFilter
    int insertNotice(TenantNoticeDTO notice);
    
    /**
     * 更新公告
     * 
     * @param notice 公告信息
     * @return 结果
     */
    @TenantDataFilter
    int updateNotice(TenantNoticeDTO notice);
    
    /**
     * 根据公告ID删除公告
     * 
     * @param noticeId 公告ID
     * @return 结果
     */
    @TenantDataFilter
    int deleteNoticeById(Long noticeId);
    
    /**
     * 批量删除公告
     * 
     * @param noticeIds 公告ID列表
     * @return 结果
     */
    @TenantDataFilter
    int deleteNoticeByIds(String noticeIds);
}