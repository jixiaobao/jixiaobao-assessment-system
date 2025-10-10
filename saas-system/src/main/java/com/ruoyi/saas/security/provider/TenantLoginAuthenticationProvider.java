package com.ruoyi.saas.security.provider;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.MessageUtils;
import com.ruoyi.common.utils.StringUtils;

import com.ruoyi.saas.context.TenantContextHolder;
// SaaSTokenService导入已删除，不再使用
import com.ruoyi.saas.service.EmailVerificationService;
import com.ruoyi.saas.service.ITenantService;
import com.ruoyi.saas.service.ITenantUserService;
import com.ruoyi.saas.service.SmsVerificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * 简单的登录日志记录器，替代AsyncManager和AsyncFactory
 */
class LoginLogRecorder {
    private static final Logger log = LoggerFactory.getLogger(LoginLogRecorder.class);
    
    /**
     * 记录登录信息
     */
    public static void recordLogininfor(String username, String status, String message) {
        log.info("用户登录信息 - 用户名: {}, 状态: {}, 消息: {}", username, status, message);
    }
}

/**
 * 租户登录认证提供者
 * 扩展默认的认证提供者，增加租户验证逻辑
 */
@Component("tenantLoginAuthenticationProvider")
public class TenantLoginAuthenticationProvider extends DaoAuthenticationProvider {

    private static final Logger log = LoggerFactory.getLogger(TenantLoginAuthenticationProvider.class);
    // 移除未使用的logger字段，使用内部类LoginLogRecorder进行日志记录
    
    @Autowired
    private ITenantService tenantService;
    
    @Autowired
    private SmsVerificationService smsVerificationService;
    
    @Autowired
    private EmailVerificationService emailVerificationService;
    
    // userDetailsService字段已删除，未被使用
    
    // saasTokenService字段已移除，未被使用
    
    @Autowired
    private ITenantUserService tenantUserService;
    
    /**
     * 线程池，用于异步处理登录日志
     */
    private static final ExecutorService executorService = Executors.newFixedThreadPool(3);

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        // 获取请求中的租户ID
        String tenantId = getTenantIdFromRequest();
        
        // 如果请求中没有租户ID，尝试从认证对象中提取
        if (StringUtils.isEmpty(tenantId) && authentication.getName().contains("@")) {
            String[] parts = authentication.getName().split("@");
            if (parts.length == 2) {
                tenantId = parts[1];
                String username = parts[0];
                authentication = new UsernamePasswordAuthenticationToken(username, authentication.getCredentials());
            }
        }
        
        // 设置默认租户ID
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        // 验证租户状态
        if (!tenantService.isTenantActive(tenantId)) {
            final String msg = MessageUtils.message("tenant.inactive.or.expired");
            final String username = authentication.getName();
            // 使用自定义日志记录器
            executorService.submit(() -> {
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
            });
            throw new ServiceException(msg);
        }
        
        // 检查租户是否过期
        if (isTenantExpired(tenantId)) {
            final String msg = MessageUtils.message("tenant.expired");
            final String username = authentication.getName();
            // 使用自定义日志记录器
            executorService.submit(() -> {
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
            });
            throw new ServiceException(msg);
        }
        
        // 设置租户上下文
        TenantContextHolder.setTenantId(tenantId);
        
        try {
            // 执行认证
            Authentication authResult = super.authenticate(authentication);
            
            // 认证成功后记录登录信息
            final String username = authentication.getName();
            final String successMsg = MessageUtils.message("user.login.success");
            executorService.submit(() -> {
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_SUCCESS, successMsg);
            });
            
            return authResult;
        } catch (BadCredentialsException e) {
            // 密码错误异常处理
            final String username = authentication.getName();
            final String passwordErrorMsg = MessageUtils.message("user.password.not.match");
            executorService.submit(() -> {
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, passwordErrorMsg);
            });
            throw e;
        } catch (Exception e) {
            // 其他异常处理
            final String username = authentication.getName();
            final String errorMsg = e.getMessage();
            executorService.submit(() -> {
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, errorMsg);
            });
            throw new AuthenticationServiceException(e.getMessage(), e);
        }
    }
    
    /**
     * 从请求中获取租户ID
     */
    private String getTenantIdFromRequest() {
        try {
            ServletRequestAttributes requestAttributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (requestAttributes != null) {
                HttpServletRequest request = requestAttributes.getRequest();
                // 从请求参数获取
                String tenantId = request.getParameter("tenantId");
                if (StringUtils.isNotEmpty(tenantId)) {
                    return tenantId;
                }
                // 从请求头获取
                tenantId = request.getHeader("X-Tenant-Id");
                if (StringUtils.isNotEmpty(tenantId)) {
                    return tenantId;
                }
            }
        } catch (Exception e) {
            // 请求上下文不可用，返回null
        }
        return null;
    }
    
    /**
     * 检查租户是否过期
     */
    private boolean isTenantExpired(String tenantId) {
        // 实际项目中应该从数据库查询租户的到期时间
        // 这里使用模拟实现
        return "expired_tenant".equals(tenantId);
    }
    
    @Override
    public void setUserDetailsService(UserDetailsService userDetailsService) {
        super.setUserDetailsService(userDetailsService);
    }
    
    /**
     * 通过验证码进行认证
     * @param username 手机号或邮箱
     * @param code 验证码
     * @param isEmail 是否为邮箱登录
     * @return 生成的token
     */
    public String authenticateByCode(String username, String code, boolean isEmail) {
        // 获取租户ID
        String tenantId = getTenantIdFromRequest();
        if (StringUtils.isEmpty(tenantId)) {
            tenantId = TenantContextHolder.DEFAULT_TENANT_ID;
        }
        
        // 验证租户状态
        if (!tenantService.isTenantActive(tenantId)) {
            String msg = MessageUtils.message("tenant.inactive.or.expired");
            LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
            throw new ServiceException(msg);
        }
        
        // 设置租户上下文
        TenantContextHolder.setTenantId(tenantId);
        
        try {
            // 验证验证码
            boolean valid = false;
            if (isEmail) {
                valid = emailVerificationService.verifyCode(username, code);
            } else {
                valid = smsVerificationService.verifyCode(username, code);
            }
            
            if (!valid) {
                String msg = MessageUtils.message("user.verification.code.error");
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
                throw new ServiceException(msg);
            }
            
            // 验证用户状态
            SysUser user = getUserByUsernameOrPhoneOrEmail(username, isEmail);
            if (user == null) {
                String msg = MessageUtils.message("user.not.exists");
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
                throw new ServiceException(msg);
            }
            
            // 检查用户状态
            if (UserStatus.DISABLE.getCode().equals(user.getStatus())) {
                String msg = MessageUtils.message("user.blocked", user.getRemark());
                LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, msg);
                throw new ServiceException(msg);
            }
            
            // 记录登录成功日志
            String successMsg = MessageUtils.message("user.login.success");
            LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_SUCCESS, successMsg);
            
            // 生成令牌（暂时返回模拟token）
            String token = "mock-token-for-" + username;
            return token;
            
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            LoginLogRecorder.recordLogininfor(username, Constants.LOGIN_FAIL, e.getMessage());
            throw new AuthenticationServiceException(e.getMessage(), e);
        }
    }
    
    /**
     * 根据用户名、手机号或邮箱获取用户
     */
    private SysUser getUserByUsernameOrPhoneOrEmail(String input, boolean isEmail) {
        try {
            // 暂时统一使用selectUserByUserNameAndTenantId方法查询用户
            return tenantUserService.selectUserByUserNameAndTenantId(input, null);
        } catch (Exception e) {
            log.error("查询用户信息失败: {}", e.getMessage());
            return null;
        }
    }
    
    // isPhoneNumber方法已删除，未被使用
}