package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.TenantState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

/**
 * 严格的租户状态机服务
 * 负责管理租户状态的转换，确保状态变更符合业务规则
 */
@Component
public class StrictTenantStateMachine {
    
    private static final Logger logger = LoggerFactory.getLogger(StrictTenantStateMachine.class);
    
    @Autowired
    private ITenantService tenantService;
    
    @Autowired
    private IAuditService auditService;
    
    /**
     * 定义允许的状态转换规则
     * 使用兼容Java 8及以下版本的方式创建集合
     */
    private final Map<TenantState, Set<TenantState>> allowedTransitions;
    
    /**
     * 静态初始化块，设置状态转换规则
     */
    {        
        allowedTransitions = new HashMap<>();
        
        // 创建并初始化各状态的允许转换目标
        Set<TenantState> createdTransitions = new HashSet<>();
        createdTransitions.add(TenantState.ACTIVE);
        createdTransitions.add(TenantState.REJECTED);
        allowedTransitions.put(TenantState.CREATED, Collections.unmodifiableSet(createdTransitions));
        
        Set<TenantState> activeTransitions = new HashSet<>();
        activeTransitions.add(TenantState.SUSPENDED);
        activeTransitions.add(TenantState.EXPIRED);
        allowedTransitions.put(TenantState.ACTIVE, Collections.unmodifiableSet(activeTransitions));
        
        Set<TenantState> suspendedTransitions = new HashSet<>();
        suspendedTransitions.add(TenantState.ACTIVE);
        suspendedTransitions.add(TenantState.EXPIRED);
        allowedTransitions.put(TenantState.SUSPENDED, Collections.unmodifiableSet(suspendedTransitions));
        
        Set<TenantState> expiredTransitions = new HashSet<>();
        expiredTransitions.add(TenantState.ACTIVE);
        expiredTransitions.add(TenantState.ARCHIVED);
        allowedTransitions.put(TenantState.EXPIRED, Collections.unmodifiableSet(expiredTransitions));
        
        Set<TenantState> rejectedTransitions = new HashSet<>();
        rejectedTransitions.add(TenantState.ARCHIVED);
        allowedTransitions.put(TenantState.REJECTED, Collections.unmodifiableSet(rejectedTransitions));
        
        // ARCHIVED是终态，不允许转换
        allowedTransitions.put(TenantState.ARCHIVED, Collections.emptySet());
    }
    
    /**
     * 执行租户状态转换
     * @param tenantId 租户ID
     * @param newState 新状态
     * @param reason 转换原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void transitionState(String tenantId, TenantState newState, String reason) {
        logger.info("开始租户状态转换: tenantId={}, toState={}, reason={}", tenantId, newState, reason);
        
        // 验证参数
        validateParameters(tenantId, newState);
        
        // 获取当前状态
        TenantState currentState = tenantService.getCurrentState(tenantId);
        logger.debug("获取当前租户状态: tenantId={}, currentState={}", tenantId, currentState);
        
        // 如果租户状态为null，表示租户不存在或状态未知
        if (currentState == null) {
            String errorMsg = String.format("租户不存在或状态未知: %s", tenantId);
            logger.error("状态转换失败: {}", errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        
        // 1. 验证状态转换是否允许
        if (!isTransitionAllowed(currentState, newState)) {
            String errorMsg = String.format("不允许从状态 %s 转换到 %s", currentState, newState);
            logger.error("状态转换验证失败: {}", errorMsg);
            throw new IllegalStateException(errorMsg);
        }
        
        // 2. 执行状态转换前验证
        validatePreConditions(tenantId, currentState, newState);
        
        // 3. 执行状态转换
        tenantService.updateState(tenantId, newState);
        logger.info("租户状态更新成功: tenantId={}, fromState={}, toState={}", tenantId, currentState, newState);
        
        // 4. 执行状态转换后操作
        executePostTransitionActions(tenantId, currentState, newState);
        
        // 5. 记录状态转换审计
        auditService.logStateTransition(tenantId, currentState, newState, reason);
        
        logger.info("租户状态转换完成: tenantId={}, fromState={}, toState={}", tenantId, currentState, newState);
    }
    
    /**
     * 验证参数有效性
     */
    private void validateParameters(String tenantId, TenantState newState) {
        if (tenantId == null || tenantId.trim().isEmpty()) {
            throw new IllegalArgumentException("租户ID不能为空");
        }
        if (newState == null) {
            throw new IllegalArgumentException("新状态不能为空");
        }
    }
    
    /**
     * 检查状态转换是否允许
     * @param from 当前状态
     * @param to 目标状态
     * @return 是否允许转换
     */
    private boolean isTransitionAllowed(TenantState from, TenantState to) {
        if (from == null) {
            return false;
        }
        Set<TenantState> allowedStates = allowedTransitions.getOrDefault(from, Collections.emptySet());
        return allowedStates.contains(to);
    }
    
    /**
     * 执行状态转换前的验证
     * @param tenantId 租户ID
     * @param currentState 当前状态
     * @param newState 新状态
     */
    private void validatePreConditions(String tenantId, TenantState currentState, TenantState newState) {
        logger.debug("执行状态转换前验证: tenantId={}, currentState={}, newState={}", 
                     tenantId, currentState, newState);
        
        // 根据不同的状态转换进行特定的验证
        switch (newState) {
            case ACTIVE:
                // 如果从EXPIRED状态激活，检查是否已经续费
                if (currentState == TenantState.EXPIRED) {
                    validateRenewal(tenantId);
                }
                break;
            case SUSPENDED:
                // 检查是否有关联的用户或资源需要处理
                validateSuspension(tenantId);
                break;
            case ARCHIVED:
                // 检查是否需要进行数据归档准备
                validateArchiving(tenantId);
                break;
            default:
                // 其他状态转换暂时不需要额外验证
                break;
        }
    }
    
    /**
     * 验证续费状态
     */
    private void validateRenewal(String tenantId) {
        // 检查租户是否已经续费
        boolean isRenewed = tenantService.hasRenewedSubscription(tenantId);
        if (!isRenewed) {
            throw new IllegalStateException("租户尚未续费，无法激活");
        }
    }
    
    /**
     * 验证暂停前的准备
     */
    private void validateSuspension(String tenantId) {
        // 可以添加暂停前的验证逻辑
        logger.debug("执行租户暂停验证: tenantId={}", tenantId);
    }
    
    /**
     * 验证归档前的准备
     */
    private void validateArchiving(String tenantId) {
        // 可以添加归档前的验证逻辑
        logger.debug("执行租户归档验证: tenantId={}", tenantId);
    }
    
    /**
     * 执行状态转换后的操作
     * @param tenantId 租户ID
     * @param previousState 之前的状态
     * @param newState 新状态
     */
    private void executePostTransitionActions(String tenantId, TenantState previousState, TenantState newState) {
        logger.debug("执行状态转换后操作: tenantId={}, previousState={}, newState={}", 
                     tenantId, previousState, newState);
        
        switch (newState) {
            case ACTIVE:
                // 激活租户相关资源
                tenantService.activateTenantResources(tenantId);
                break;
            case SUSPENDED:
                // 暂停租户相关资源
                tenantService.suspendTenantResources(tenantId);
                break;
            case EXPIRED:
                // 处理过期逻辑
                tenantService.handleTenantExpiration(tenantId);
                break;
            case ARCHIVED:
                // 归档租户数据
                tenantService.archiveTenantData(tenantId);
                break;
            default:
                // 其他状态转换暂时不需要额外操作
                break;
        }
    }
}