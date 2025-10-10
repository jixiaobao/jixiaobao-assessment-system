package com.ruoyi.saas.service;

import com.ruoyi.saas.domain.TenantState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 租户状态机测试类
 * 测试状态转换规则和状态管理功能
 */
public class StrictTenantStateMachineTest {

    @Mock
    private ITenantService tenantService;

    @Mock
    private IAuditService auditService;

    @InjectMocks
    private StrictTenantStateMachine stateMachine;

    private String testTenantId = "test-tenant-001";

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试从CREATED状态到ACTIVE状态的合法转换
     */
    @Test
    public void testValidTransitionFromCreatedToActive() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.CREATED);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.ACTIVE, "租户审核通过");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.ACTIVE);
        // 验证调用了资源激活方法
        verify(tenantService).activateTenantResources(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.CREATED, TenantState.ACTIVE, "租户审核通过");
    }

    /**
     * 测试从CREATED状态到REJECTED状态的合法转换
     */
    @Test
    public void testValidTransitionFromCreatedToRejected() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.CREATED);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.REJECTED, "租户信息审核未通过");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.REJECTED);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.CREATED, TenantState.REJECTED, "租户信息审核未通过");
    }

    /**
     * 测试从ACTIVE状态到SUSPENDED状态的合法转换
     */
    @Test
    public void testValidTransitionFromActiveToSuspended() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.ACTIVE);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.SUSPENDED, "用户违规操作");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.SUSPENDED);
        // 验证调用了资源暂停方法
        verify(tenantService).suspendTenantResources(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.ACTIVE, TenantState.SUSPENDED, "用户违规操作");
    }

    /**
     * 测试从SUSPENDED状态到ACTIVE状态的合法转换
     */
    @Test
    public void testValidTransitionFromSuspendedToActive() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.SUSPENDED);
        when(tenantService.hasRenewedSubscription(testTenantId)).thenReturn(true);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.ACTIVE, "租户问题已解决，恢复使用");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.ACTIVE);
        // 验证调用了资源激活方法
        verify(tenantService).activateTenantResources(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.SUSPENDED, TenantState.ACTIVE, "租户问题已解决，恢复使用");
    }

    /**
     * 测试从EXPIRED状态到ACTIVE状态的合法转换
     */
    @Test
    public void testValidTransitionFromExpiredToActive() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.EXPIRED);
        when(tenantService.hasRenewedSubscription(testTenantId)).thenReturn(true);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.ACTIVE, "租户已续费，恢复使用");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.ACTIVE);
        // 验证调用了资源激活方法
        verify(tenantService).activateTenantResources(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.EXPIRED, TenantState.ACTIVE, "租户已续费，恢复使用");
    }

    /**
     * 测试从EXPIRED状态到ARCHIVED状态的合法转换
     */
    @Test
    public void testValidTransitionFromExpiredToArchived() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.EXPIRED);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.ARCHIVED, "租户过期时间过长，数据归档");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.ARCHIVED);
        // 验证调用了数据归档方法
        verify(tenantService).archiveTenantData(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.EXPIRED, TenantState.ARCHIVED, "租户过期时间过长，数据归档");
    }

    /**
     * 测试非法状态转换 - 从CREATED直接到SUSPENDED
     */
    @Test
    public void testInvalidTransitionFromCreatedToSuspended() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.CREATED);

        // 验证抛出IllegalStateException异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            stateMachine.transitionState(testTenantId, TenantState.SUSPENDED, "非法转换测试");
        });

        // 验证异常消息
        assertTrue(exception.getMessage().contains("不允许从状态 CREATED 转换到 SUSPENDED"));

        // 验证没有更新状态
        verify(tenantService, never()).updateState(anyString(), any());
        // 验证没有记录审计日志
        verify(auditService, never()).logStateTransition(anyString(), any(), any(), anyString());
    }

    /**
     * 测试非法状态转换 - 从ARCHIVED到其他状态（终态）
     */
    @Test
    public void testInvalidTransitionFromArchived() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.ARCHIVED);

        // 验证抛出IllegalStateException异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            stateMachine.transitionState(testTenantId, TenantState.ACTIVE, "尝试从归档状态恢复");
        });

        // 验证异常消息
        assertTrue(exception.getMessage().contains("不允许从状态 ARCHIVED 转换到 ACTIVE"));

        // 验证没有更新状态
        verify(tenantService, never()).updateState(anyString(), any());
    }

    /**
     * 测试状态转换前置条件检查 - 从EXPIRED到ACTIVE但未续费
     */
    @Test
    public void testPreconditionFailureFromExpiredToActive() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.EXPIRED);
        when(tenantService.hasRenewedSubscription(testTenantId)).thenReturn(false);

        // 验证抛出IllegalStateException异常
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            stateMachine.transitionState(testTenantId, TenantState.ACTIVE, "未续费尝试激活");
        });

        // 验证异常消息
        assertTrue(exception.getMessage().contains("租户未续费，无法激活"));

        // 验证没有更新状态
        verify(tenantService, never()).updateState(anyString(), any());
    }

    /**
     * 测试从ACTIVE状态到EXPIRED状态的合法转换
     */
    @Test
    public void testValidTransitionFromActiveToExpired() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.ACTIVE);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.EXPIRED, "订阅到期未续费");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.EXPIRED);
        // 验证调用了过期处理方法
        verify(tenantService).handleTenantExpiration(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.ACTIVE, TenantState.EXPIRED, "订阅到期未续费");
    }

    /**
     * 测试从SUSPENDED状态到EXPIRED状态的合法转换
     */
    @Test
    public void testValidTransitionFromSuspendedToExpired() {
        // 设置mock行为
        when(tenantService.getCurrentState(testTenantId)).thenReturn(TenantState.SUSPENDED);

        // 执行状态转换
        stateMachine.transitionState(testTenantId, TenantState.EXPIRED, "暂停状态下订阅到期");

        // 验证状态更新
        verify(tenantService).updateState(testTenantId, TenantState.EXPIRED);
        // 验证调用了过期处理方法
        verify(tenantService).handleTenantExpiration(testTenantId);
        // 验证记录了审计日志
        verify(auditService).logStateTransition(testTenantId, TenantState.SUSPENDED, TenantState.EXPIRED, "暂停状态下订阅到期");
    }
}