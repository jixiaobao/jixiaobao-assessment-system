package com.ruoyi.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.system.domain.SysNotice;
import com.ruoyi.system.mapper.SysNoticeMapper;
import com.ruoyi.system.service.ITenantNoticeService;

/**
 * 租户级消息通知服务实现
 * 
 * @author ruoyi
 */
@Service
public class TenantNoticeServiceImpl extends SysNoticeServiceImpl implements ITenantNoticeService
{
    @Autowired
    private SysNoticeMapper noticeMapper;

    /**
     * 发送租户专属通知
     * 
     * @param tenantId 租户ID
     * @param notice 通知信息
     * @return 结果
     */
    @Override
    public int sendTenantNotice(String tenantId, SysNotice notice)
    {
        // 设置指定租户ID
        notice.setTenantId(tenantId);
        return noticeMapper.insertNotice(notice);
    }

    /**
     * 发送全局通知（所有租户可见）
     * 
     * @param notice 通知信息
     * @return 结果
     */
    @Override
    public int sendGlobalNotice(SysNotice notice)
    {
        // 设置租户ID为null表示全局通知
        notice.setTenantId(null);
        return noticeMapper.insertNotice(notice);
    }

    /**
     * 查询指定租户的通知列表
     * 
     * @param tenantId 租户ID
     * @return 通知列表
     */
    @Override
    public List<SysNotice> selectTenantNotices(String tenantId)
    {
        SysNotice notice = new SysNotice();
        notice.setTenantId(tenantId);
        return noticeMapper.selectNoticeList(notice);
    }

    /**
     * 查询当前租户的有效通知数量
     * 
     * @return 有效通知数量
     */
    @Override
    public int countCurrentTenantActiveNotices()
    {
        // 基础实现，由SaaS模块通过AOP增强
        SysNotice notice = new SysNotice();
        notice.setStatus("0"); // 假设0表示有效状态
        List<SysNotice> notices = noticeMapper.selectNoticeList(notice);
        return notices != null ? notices.size() : 0;
    }
    
    /**
     * 标记通知为已读
     * 
     * @param noticeId 通知ID
     * @return 结果
     */
    @Override
    public int markNoticeAsRead(Long noticeId)
    {
        // 基础实现，由SaaS模块通过AOP增强
        SysNotice notice = new SysNotice();
        notice.setNoticeId(noticeId);
        notice.setReadFlag("1"); // 1表示已读
        return noticeMapper.updateNotice(notice);
    }
    
    /**
     * 标记当前租户的所有通知为已读
     * 
     * @return 结果
     */
    @Override
    public int markAllNoticesAsRead()
    {
        // 基础实现，由SaaS模块通过AOP增强
        return 0;
    }
}