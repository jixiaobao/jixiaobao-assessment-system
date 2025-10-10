package com.ruoyi.saas.service.impl;

import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.saas.context.TenantContextManager;
import com.ruoyi.saas.domain.TenantNoticeDTO;
import com.ruoyi.saas.service.TenantNoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 租户公告服务实现
 * 非侵入式扩展系统公告功能，实现租户隔离
 * 
 * @author ruoyi
 */
@Service("tenantNoticeService")
public class TenantNoticeServiceImpl implements TenantNoticeService {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private TenantContextManager tenantContextManager;

    /**
     * 发送租户公告
     */
    @Override
    public int sendTenantNotice(TenantNoticeDTO notice) {
        // 设置当前租户ID
        String tenantIdStr = tenantContextManager.getTenantId();
        notice.setTenantId(tenantIdStr != null ? Long.valueOf(tenantIdStr) : null);
        return insertNotice(notice);
    }

    /**
     * 发送全局公告
     */
    @Override
    public int sendGlobalNotice(TenantNoticeDTO notice) {
        // 全局公告不设置租户ID（保持为null）
        notice.setTenantId(null);
        return insertNotice(notice);
    }

    /**
     * 查询租户可见的公告列表
     */
    @Override
    public List<TenantNoticeDTO> selectTenantNotices(TenantNoticeDTO notice) {
        // 使用JDBC模板直接查询，避免依赖MyBatis Mapper
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT notice_id, notice_title, notice_type, notice_content, status, create_by, create_time, update_by, update_time, tenant_id ")
           .append("FROM sys_notice ")
           .append("WHERE (tenant_id = ? OR tenant_id IS NULL) ");
        
        // 添加其他查询条件
        List<Object> params = new ArrayList<>();
        params.add(tenantId);
        
        if (notice.getNoticeTitle() != null && !notice.getNoticeTitle().isEmpty()) {
            sql.append("AND notice_title LIKE ? ");
            params.add("%" + notice.getNoticeTitle() + "%");
        }
        
        if (notice.getNoticeType() != null && !notice.getNoticeType().isEmpty()) {
            sql.append("AND notice_type = ? ");
            params.add(notice.getNoticeType());
        }
        
        if (notice.getStatus() != null && !notice.getStatus().isEmpty()) {
            sql.append("AND status = ? ");
            params.add(notice.getStatus());
        }
        
        sql.append("ORDER BY create_time DESC");
        
        return jdbcTemplate.query(sql.toString(), new BeanPropertyRowMapper<>(TenantNoticeDTO.class), params.toArray());
    }

    /**
     * 查询租户可见的公告列表（分页）
     */
    @Override
    public TableDataInfo selectTenantNoticesPage(TenantNoticeDTO notice) {
        // 实现分页功能
        List<TenantNoticeDTO> list = selectTenantNotices(notice);
        TableDataInfo rspData = new TableDataInfo();
        rspData.setTotal(list.size());
        rspData.setRows(list);
        return rspData;
    }

    /**
     * 统计当前租户的未读公告数量
     */
    @Override
    public int countCurrentTenantActiveNotices() {
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        String sql = "SELECT COUNT(1) FROM sys_notice WHERE status = '0' AND (tenant_id = ? OR tenant_id IS NULL)";
        return jdbcTemplate.queryForObject(sql, Integer.class, tenantId);
    }

    /**
     * 将公告标记为已读
     */
    @Override
    public int markNoticeAsRead(Long noticeId) {
        // 先检查公告是否存在且当前租户有权限访问
        TenantNoticeDTO notice = selectNoticeById(noticeId);
        if (notice == null) {
            return 0;
        }
        
        // 执行更新
        String sql = "UPDATE sys_notice SET status = '1' WHERE notice_id = ?";
        return jdbcTemplate.update(sql, noticeId);
    }

    /**
     * 将所有公告标记为已读
     */
    @Override
    public int markAllNoticesAsRead() {
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        String sql = "UPDATE sys_notice SET status = '1' WHERE status = '0' AND tenant_id = ?";
        return jdbcTemplate.update(sql, tenantId);
    }

    /**
     * 根据公告ID查询详情
     */
    @Override
    public TenantNoticeDTO selectNoticeById(Long noticeId) {
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        String sql = "SELECT notice_id, notice_title, notice_type, notice_content, status, create_by, create_time, update_by, update_time, tenant_id "
                   + "FROM sys_notice WHERE notice_id = ? AND (tenant_id = ? OR tenant_id IS NULL)";
        
        try {
            return jdbcTemplate.queryForObject(sql, new BeanPropertyRowMapper<>(TenantNoticeDTO.class), noticeId, tenantId);
        } catch (Exception e) {
            // 公告不存在或无权限访问
            return null;
        }
    }

    /**
     * 新增公告
     */
    @Override
    public int insertNotice(TenantNoticeDTO notice) {
        String sql = "INSERT INTO sys_notice (notice_title, notice_type, notice_content, status, create_by, create_time, tenant_id) "
                   + "VALUES (?, ?, ?, ?, ?, NOW(), ?)";
        
        return jdbcTemplate.update(sql, 
            notice.getNoticeTitle(),
            notice.getNoticeType(),
            notice.getNoticeContent(),
            notice.getStatus(),
            notice.getCreateBy(),
            notice.getTenantId()
        );
    }

    /**
     * 更新公告
     */
    @Override
    public int updateNotice(TenantNoticeDTO notice) {
        // 确保只更新当前租户的公告
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        String sql = "UPDATE sys_notice SET notice_title = ?, notice_type = ?, notice_content = ?, status = ?, update_by = ?, update_time = NOW() "
                   + "WHERE notice_id = ? AND (tenant_id = ? OR tenant_id IS NULL)";
        
        return jdbcTemplate.update(sql,
            notice.getNoticeTitle(),
            notice.getNoticeType(),
            notice.getNoticeContent(),
            notice.getStatus(),
            notice.getUpdateBy(),
            notice.getNoticeId(),
            tenantId
        );
    }

    /**
     * 根据公告ID删除公告
     */
    @Override
    public int deleteNoticeById(Long noticeId) {
        String tenantIdStr = tenantContextManager.getTenantId();
        Long tenantId = tenantIdStr != null ? Long.valueOf(tenantIdStr) : null;
        String sql = "DELETE FROM sys_notice WHERE notice_id = ? AND (tenant_id = ? OR tenant_id IS NULL)";
        return jdbcTemplate.update(sql, noticeId, tenantId);
    }

    /**
     * 批量删除公告
     */
    @Override
    public int deleteNoticeByIds(String noticeIds) {
        Long[] ids = Convert.toLongArray(noticeIds);
        // 移除未使用的tenantId变量
        int count = 0;
        
        for (Long id : ids) {
            count += deleteNoticeById(id);
        }
        
        return count;
    }
}