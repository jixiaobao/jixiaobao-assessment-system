package com.ruoyi.system.service;

import java.util.List;
import com.ruoyi.system.domain.SysNotice;

/**
 * 租户级消息通知服务接口
 * 
 * @author ruoyi
 */
public interface ITenantNoticeService extends ISysNoticeService
{
    /**
     * 发送租户专属通知
     * 
     * @param tenantId 租户ID
     * @param notice 通知信息
     * @return 结果
     */
    public int sendTenantNotice(String tenantId, SysNotice notice);
    
    /**
     * 发送全局通知（所有租户可见）
     * 
     * @param notice 通知信息
     * @return 结果
     */
    public int sendGlobalNotice(SysNotice notice);
    
    /**
     * 查询指定租户的通知列表
     * 
     * @param tenantId 租户ID
     * @return 通知列表
     */
    public List<SysNotice> selectTenantNotices(String tenantId);
    
    /**
     * 查询当前租户的有效通知数量
     * 
     * @return 有效通知数量
     */
    public int countCurrentTenantActiveNotices();
    
    /**
     * 标记通知为已读
     * 
     * @param noticeId 通知ID
     * @return 结果
     */
    public int markNoticeAsRead(Long noticeId);
    
    /**
     * 标记所有通知为已读
     * 
     * @return 结果
     */
    public int markAllNoticesAsRead();
}