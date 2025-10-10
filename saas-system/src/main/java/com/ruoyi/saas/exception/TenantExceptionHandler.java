package com.ruoyi.saas.exception;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.html.EscapeUtil;
import com.ruoyi.saas.context.TenantContextHolder;
import com.ruoyi.saas.service.ExceptionAggregationService;
import com.ruoyi.saas.service.ExceptionAlertService;
// 移除未使用的异常类导入
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * 租户级全局异常处理器
 * 统一处理租户相关的异常情况，增强系统的异常处理能力
 */
@RestControllerAdvice
public class TenantExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(TenantExceptionHandler.class);

    @Autowired(required = false)
    private ExceptionAggregationService exceptionAggregationService;
    
    @Autowired(required = false)
    private ExceptionAlertService exceptionAlertService;

    /**
     * 处理租户未激活异常
     */
    @ExceptionHandler(TenantNotActiveException.class)
    public AjaxResult handleTenantNotActiveException(TenantNotActiveException ex, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.warn("租户[{}]未激活异常: 请求地址'{}', 消息'{}'", tenantId, requestURI, ex.getMessage());
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(ex, request, tenantId);
        
        return AjaxResult.error(403, ex.getMessage());
    }

    /**
     * 处理租户安全异常
     */
    @ExceptionHandler(SecurityException.class)
    public AjaxResult handleSecurityException(SecurityException ex, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.warn("租户[{}]安全异常: 请求地址'{}', 消息'{}'", tenantId, requestURI, ex.getMessage());
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(ex, request, tenantId);
        
        return AjaxResult.error(403, ex.getMessage());
    }

    /**
     * 处理租户相关的运行时异常
     */
    @ExceptionHandler(value = {
        TenantRuntimeException.class,
        TenantNotFoundException.class,
        TenantAccessDeniedException.class
    })
    public AjaxResult handleTenantRuntimeException(RuntimeException ex, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.error("租户[{}]运行时异常: 请求地址'{}'", tenantId, requestURI, ex);
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(ex, request, tenantId);
        
        // 根据不同的异常类型返回不同的状态码
        Integer code = 500; // INTERNAL_SERVER_ERROR
        if (ex instanceof TenantNotFoundException) {
            code = 404; // NOT_FOUND
        } else if (ex instanceof TenantAccessDeniedException) {
            code = 403; // FORBIDDEN
        }
        
        return AjaxResult.error(code, maskSensitiveInfo(ex.getMessage()));
    }

    /**
     * 处理业务异常，增加租户上下文信息
     */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException ex, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.error("租户[{}]业务异常: 请求地址'{}'", tenantId, requestURI, ex);
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(ex, request, tenantId);
        
        Integer code = ex.getCode();
        String message = maskSensitiveInfo(ex.getMessage());
        return StringUtils.isNotNull(code) ? AjaxResult.error(code, message) : AjaxResult.error(message);
    }

    /**
     * 处理权限校验异常，增加租户上下文信息
     */
    @ExceptionHandler(AccessDeniedException.class)
    public AjaxResult handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.error("租户[{}]权限校验失败: 请求地址'{}'", tenantId, requestURI, e);
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(e, request, tenantId);
        
        return AjaxResult.error(403, "没有权限，请联系管理员授权");
    }

    /**
     * 处理未知的运行时异常，增加租户上下文信息
     * 注意：确保此方法不会与TenantRuntimeException及其子类的处理冲突
     */
    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        // 如果是TenantRuntimeException或其子类，这里不会被调用，因为更具体的处理器已经捕获了
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.error("租户[{}]未知运行时异常: 请求地址'{}'", tenantId, requestURI, e);
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(e, request, tenantId);
        
        return AjaxResult.error(maskSensitiveInfo(e.getMessage()));
    }

    /**
     * 处理系统异常，增加租户上下文信息
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e, HttpServletRequest request) {
        String tenantId = TenantContextHolder.getTenantIdOrDefault();
        String requestURI = request.getRequestURI();
        log.error("租户[{}]系统异常: 请求地址'{}'", tenantId, requestURI, e);
        
        // 记录异常用于聚合分析
        recordExceptionForAnalysis(e, request, tenantId);
        
        return AjaxResult.error("系统异常，请稍后重试");
    }

    /**
     * 记录异常用于聚合分析并发送告警
     */
    private void recordExceptionForAnalysis(Exception ex, HttpServletRequest request, String tenantId) {
        // 记录异常到聚合服务
        if (exceptionAggregationService != null) {
            try {
                exceptionAggregationService.recordException(ex, request, tenantId);
            } catch (Exception e) {
                // 确保异常记录失败不会影响主流程
                log.error("记录异常用于聚合分析失败", e);
            }
        }
        
        // 发送异常告警
        if (exceptionAlertService != null) {
            try {
                // 根据异常类型决定是否需要告警
                if (shouldSendAlert(ex)) {
                    exceptionAlertService.sendAlert(ex, request, tenantId);
                }
            } catch (Exception e) {
                // 确保告警发送失败不会影响主流程
                log.error("发送异常告警失败", e);
            }
        }
    }
    
    /**
     * 判断是否需要发送告警
     */
    private boolean shouldSendAlert(Exception ex) {
        // 运行时异常发送告警
        if (ex instanceof RuntimeException) {
            return true;
        }
        // 业务异常只有严重的才发送告警
        if (ex instanceof ServiceException) {
            ServiceException se = (ServiceException) ex;
            Integer code = se.getCode();
            return code != null && code >= 500 && code < 600;
        }
        // 权限异常通常不需要告警
        if (ex instanceof AccessDeniedException) {
            return false;
        }
        // 默认发送告警
        return true;
    }

    /**
     * 屏蔽敏感信息
     */
    private String maskSensitiveInfo(String message) {
        if (message == null) {
            return null;
        }
        // 转义HTML特殊字符，防止XSS攻击
        String escaped = EscapeUtil.clean(message);
        // 屏蔽可能的密码、token等敏感信息
        String result = escaped.replaceAll("(?i)(password|token|secret|key)=\\S*", "$1=***");
        result = result.replaceAll("(?i)(密码|密钥|令牌)=\\S*", "$1=***");
        return result;
    }

    /**
     * 添加租户相关异常类型
     */
}

// 异常类已移至单独文件中定义