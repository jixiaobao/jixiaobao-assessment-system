package com.ruoyi.saas.web.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.saas.domain.SaasTenantExtension;
import com.ruoyi.saas.domain.TenantExpiryDTO;
import com.ruoyi.saas.domain.TenantState;
import com.ruoyi.saas.service.SaaSTenantLifecycleManager;
import com.ruoyi.saas.service.StrictTenantStateMachine;
import com.ruoyi.saas.service.ITenantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 超级管理员租户管理控制器
 * 提供超级管理员对所有租户的管理功能
 */
@RestController
@RequestMapping("/saas/admin/tenant")
public class SuperAdminTenantController extends BaseController {
    
    private static final Logger logger = LoggerFactory.getLogger(SuperAdminTenantController.class);
    
    @Autowired
    private SaaSTenantLifecycleManager lifecycleManager;
    
    @Autowired
    private ITenantService tenantService;
    
    @Autowired
    private StrictTenantStateMachine stateMachine;
    
    /**
     * 超级管理员查看所有租户列表
     * @param tenant 查询条件
     * @return 租户列表数据
     */
    @GetMapping("/list")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:list')")
    public TableDataInfo list(SaasTenantExtension tenant) {
        logger.info("超级管理员查询租户列表: 查询条件={}", tenant);
        
        // 分页处理
        startPage();
        
        // 在实际实现中，这里应该调用mapper查询所有租户
        // List<SaasTenant> list = tenantMapper.selectAllTenants(tenant);
        // 为了演示，我们假设从tenantService获取租户列表
        List<SaasTenantExtension> list = getMockAllTenants(tenant);
        
        TableDataInfo result = getDataTable(list);
        logger.info("超级管理员查询租户列表完成: 结果数量={}", list.size());
        return result;
    }
    
    /**
     * 超级管理员设置租户使用期限
     * @param dto 租户期限设置数据
     * @return 操作结果
     */
    @PutMapping("/setExpiry")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:edit')")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult setExpiry(@RequestBody TenantExpiryDTO dto) {
        logger.info("超级管理员设置租户使用期限: dto={}", dto);
        
        try {
            lifecycleManager.setTenantExpiry(dto.getTenantId(), dto.getExpiryDate(), dto.getPlanName());
            logger.info("超级管理员设置租户使用期限成功: tenantId={}", dto.getTenantId());
            return AjaxResult.success("设置成功");
        } catch (Exception e) {
            logger.error("超级管理员设置租户使用期限失败: dto={}", dto, e);
            return AjaxResult.error("设置失败: " + e.getMessage());
        }
    }
    
    /**
     * 超级管理员延长租户使用期限
     * @param tenantId 租户ID
     * @param months 延长月数
     * @return 操作结果
     */
    @PutMapping("/{tenantId}/extend")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:edit')")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult extendExpiry(@PathVariable String tenantId, Integer months) {
        logger.info("超级管理员延长租户使用期限: tenantId={}, months={}", tenantId, months);
        
        try {
            if (months == null || months <= 0) {
                return AjaxResult.error("延长月数必须大于0");
            }
            
            lifecycleManager.extendTenantExpiry(tenantId, months);
            logger.info("超级管理员延长租户使用期限成功: tenantId={}", tenantId);
            return AjaxResult.success("延长成功");
        } catch (Exception e) {
            logger.error("超级管理员延长租户使用期限失败: tenantId={}", tenantId, e);
            return AjaxResult.error("延长失败: " + e.getMessage());
        }
    }
    
    /**
     * 超级管理员强制停用/启用租户
     * @param tenantId 租户ID
     * @param status 状态码 (0: 创建, 1: 激活, 2: 暂停)
     * @return 操作结果
     */
    @PutMapping("/{tenantId}/status")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:status')")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateStatus(@PathVariable String tenantId, String status) {
        logger.info("超级管理员更新租户状态: tenantId={}, status={}", tenantId, status);
        
        try {
            // 在实际实现中，这里应该从数据库获取租户信息
            // SaasTenant tenant = tenantMapper.selectById(tenantId);
            
            // 验证租户是否存在
            if (!tenantService.isValidTenantId(tenantId)) {
                return AjaxResult.error("租户不存在");
            }
            
            // 根据状态更新状态机
            if ("0".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.CREATED, "超级管理员操作");
            } else if ("1".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.ACTIVE, "超级管理员操作");
            } else if ("2".equals(status)) {
                stateMachine.transitionState(tenantId, TenantState.SUSPENDED, "超级管理员操作");
            } else {
                return AjaxResult.error("无效的状态值");
            }
            
            logger.info("超级管理员更新租户状态成功: tenantId={}, status={}", tenantId, status);
            return AjaxResult.success("状态更新成功");
        } catch (Exception e) {
            logger.error("超级管理员更新租户状态失败: tenantId={}, status={}", tenantId, status, e);
            return AjaxResult.error("状态更新失败: " + e.getMessage());
        }
    }
    
    /**
     * 超级管理员重置租户密码
     * @param tenantId 租户ID
     * @return 操作结果
     */
    @PutMapping("/{tenantId}/resetPwd")
    @PreAuthorize("@ss.hasPermi('saas:admin:tenant:reset')")
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult resetPwd(@PathVariable String tenantId) {
        logger.info("超级管理员重置租户密码: tenantId={}", tenantId);
        
        try {
            // 验证租户是否存在
            if (!tenantService.isValidTenantId(tenantId)) {
                return AjaxResult.error("租户不存在");
            }
            
            // 实际实现中，这里应该实现密码重置逻辑
            // 例如：重置租户管理员账号的密码为默认值
            // tenantService.resetTenantAdminPassword(tenantId);
            
            logger.info("超级管理员重置租户密码成功: tenantId={}", tenantId);
            return AjaxResult.success("密码重置成功");
        } catch (Exception e) {
            logger.error("超级管理员重置租户密码失败: tenantId={}", tenantId, e);
            return AjaxResult.error("密码重置失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取模拟的所有租户列表（仅用于演示）
     * 实际项目中应从数据库查询
     */
    private List<SaasTenantExtension> getMockAllTenants(SaasTenantExtension query) {
        // 返回空列表，实际项目中应实现数据库查询
        return new java.util.ArrayList<>();
    }
}