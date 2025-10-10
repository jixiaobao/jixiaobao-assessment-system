package com.ruoyi.saas.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.saas.compliance.BackupPolicy;
import com.ruoyi.saas.compliance.TenantBackup;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ITenantBackupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租户备份控制器
 * 提供租户数据备份和恢复的API接口
 */
@RestController
@RequestMapping("/saas/backup")
public class TenantBackupController extends BaseController {
    
    @Autowired
    private ITenantBackupService backupService;
    
    /**
     * 执行手动备份
     * @param backupName 备份名称
     * @param includeAttachments 是否包含附件
     * @param remark 备注
     * @return 备份任务ID
     */
    @PreAuthorize("hasPermission('saas:backup:create')")
    @PostMapping("/manual")
    public AjaxResult manualBackup(
            @RequestParam String backupName,
            @RequestParam(defaultValue = "true") boolean includeAttachments,
            @RequestParam(required = false) String remark) {
        
        String tenantId = TenantContextHolder.getTenantId();
        String backupId = backupService.performManualBackup(tenantId, backupName, includeAttachments, remark);
        return AjaxResult.success("备份任务已启动", backupId);
    }
    
    /**
     * 获取备份状态
     * @param backupId 备份ID
     * @return 备份信息
     */
    @PreAuthorize("hasPermission('saas:backup:view')")
    @GetMapping("/status/{backupId}")
    public AjaxResult getBackupStatus(@PathVariable String backupId) {
        TenantBackup backup = backupService.getBackupStatus(backupId);
        if (backup == null) {
            return AjaxResult.error("备份记录不存在");
        }
        return AjaxResult.success(backup);
    }
    
    /**
     * 获取租户的所有备份记录
     * @return 备份记录列表
     */
    @PreAuthorize("hasPermission('saas:backup:list')")
    @GetMapping("/list")
    public AjaxResult getBackupList() {
        String tenantId = TenantContextHolder.getTenantId();
        List<TenantBackup> backups = backupService.getTenantBackups(tenantId);
        return AjaxResult.success(backups);
    }
    
    /**
     * 删除指定备份
     * @param backupId 备份ID
     * @return 删除结果
     */
    @PreAuthorize("hasPermission('saas:backup:delete')")
    @DeleteMapping("/{backupId}")
    public AjaxResult deleteBackup(@PathVariable String backupId) {
        boolean success = backupService.deleteBackup(backupId);
        if (success) {
            return AjaxResult.success("备份删除成功");
        } else {
            return AjaxResult.error("备份删除失败");
        }
    }
    
    /**
     * 从备份恢复数据
     * @param backupId 备份ID
     * @param targetTenantId 目标租户ID（管理员使用，可选）
     * @return 恢复任务ID
     */
    @PreAuthorize("hasPermission('saas:backup:restore')")
    @PostMapping("/restore/{backupId}")
    public AjaxResult restoreFromBackup(
            @PathVariable String backupId,
            @RequestParam(required = false) String targetTenantId) {
        
        // 验证目标租户ID权限
        if (targetTenantId != null) {
            logger.info("Cross-tenant restore requested from {} to {}", 
                      TenantContextHolder.getTenantId(), targetTenantId);
            
            // 实际项目中应添加以下权限检查：
            // 1. 检查当前用户是否具有SAAS_ADMIN角色
            // 2. 或者检查当前用户是否有特定的跨租户操作权限
            // 3. 记录跨租户操作的审计日志
            // 示例：SecurityUtils.hasRole("SAAS_ADMIN") || securityService.hasCrossTenantPermission(targetTenantId)
            // 为了演示，暂时允许跨租户恢复，生产环境必须实现严格的权限控制
        }
        
        String actualTargetTenantId = targetTenantId != null ? targetTenantId : TenantContextHolder.getTenantId();
        String restoreTaskId = backupService.restoreFromBackup(backupId, actualTargetTenantId);
        return AjaxResult.success("数据恢复任务已启动", restoreTaskId);
    }
    
    /**
     * 配置备份策略
     * @param policy 备份策略
     * @return 配置结果
     */
    @PreAuthorize("hasPermission('saas:backup:config')")
    @PostMapping("/policy")
    public AjaxResult configureBackupPolicy(@RequestBody BackupPolicy policy) {
        String tenantId = TenantContextHolder.getTenantId();
        policy.setTenantId(tenantId);
        
        boolean success = backupService.configureBackupPolicy(policy);
        if (success) {
            return AjaxResult.success("备份策略配置成功");
        } else {
            return AjaxResult.error("备份策略配置失败");
        }
    }
    
    /**
     * 获取备份策略
     * @return 备份策略
     */
    @PreAuthorize("hasPermission('saas:backup:config')")
    @GetMapping("/policy")
    public AjaxResult getBackupPolicy() {
        String tenantId = TenantContextHolder.getTenantId();
        BackupPolicy policy = backupService.getBackupPolicy(tenantId);
        return AjaxResult.success(policy);
    }
    
    /**
     * 验证备份完整性
     * @param backupId 备份ID
     * @return 验证结果
     */
    @PreAuthorize("hasPermission('saas:backup:verify')")
    @GetMapping("/verify/{backupId}")
    public AjaxResult verifyBackup(@PathVariable String backupId) {
        boolean integrity = backupService.verifyBackupIntegrity(backupId);
        if (integrity) {
            return AjaxResult.success("备份完整性验证通过");
        } else {
            return AjaxResult.error("备份文件不完整或已损坏");
        }
    }
}