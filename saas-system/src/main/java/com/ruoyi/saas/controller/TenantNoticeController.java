package com.ruoyi.saas.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.domain.TenantNoticeDTO;
import com.ruoyi.saas.service.TenantNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
/**
 * 租户公告控制器
 * 提供租户特定的公告管理功能
 * 
 * @author ruoyi
 */
@RestController
@RequestMapping("/saas/tenant/notice")
public class TenantNoticeController extends BaseController {

    @Autowired
    private TenantNoticeService tenantNoticeService;

    /**
     * 获取公告列表
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:list')")
    @GetMapping("/list")
    public TableDataInfo list(TenantNoticeDTO notice) {
        // 使用BaseController中的方法或从上下文获取租户ID
        return tenantNoticeService.selectTenantNoticesPage(notice);
    }

    /**
     * 根据公告编号获取详细信息
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:query')")
    @GetMapping(value = "/{noticeId}")
    public AjaxResult getInfo(@PathVariable Long noticeId) {
        return AjaxResult.success(tenantNoticeService.selectNoticeById(noticeId));
    }

    /**
     * 新增租户公告
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:add')")
    @PostMapping
    public AjaxResult add(@RequestBody TenantNoticeDTO notice) {
        notice.setCreateBy(getUsername());
        return toAjax(tenantNoticeService.sendTenantNotice(notice));
    }

    /**
     * 新增全局公告
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:addGlobal')")
    @PostMapping("/global")
    public AjaxResult addGlobal(@RequestBody TenantNoticeDTO notice) {
        notice.setCreateBy(getUsername());
        return toAjax(tenantNoticeService.sendGlobalNotice(notice));
    }

    /**
     * 修改公告
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody TenantNoticeDTO notice) {
        notice.setUpdateBy(getUsername());
        return toAjax(tenantNoticeService.updateNotice(notice));
    }

    /**
     * 删除公告
     */
    @PreAuthorize("@ss.hasPermi('saas:tenant:notice:remove')")
    @DeleteMapping("/{noticeIds}")
    public AjaxResult remove(@PathVariable String noticeIds) {
        return toAjax(tenantNoticeService.deleteNoticeByIds(noticeIds));
    }

    /**
     * 获取未读公告数量
     */
    @GetMapping("/unreadCount")
    public AjaxResult getUnreadCount() {
        return AjaxResult.success(tenantNoticeService.countCurrentTenantActiveNotices());
    }

    /**
     * 标记公告为已读
     */
    @PutMapping("/read/{noticeId}")
    public AjaxResult markAsRead(@PathVariable Long noticeId) {
        return toAjax(tenantNoticeService.markNoticeAsRead(noticeId));
    }

    /**
     * 标记所有公告为已读
     */
    @PutMapping("/readAll")
    public AjaxResult markAllAsRead() {
        return toAjax(tenantNoticeService.markAllNoticesAsRead());
    }
}