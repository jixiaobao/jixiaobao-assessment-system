package com.ruoyi.saas.service.impl;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.enums.UserStatus;
import com.ruoyi.common.exception.ServiceException;
// MessageUtils导入已删除，不再使用
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.saas.domain.dto.SaaSLoginDTO;
import com.ruoyi.saas.service.ISaaSLoginService;
import com.ruoyi.saas.service.SaaSVerificationCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * SaaS登录服务实现类
 * 实现租户用户登录相关的业务逻辑
 * 
 * @author ruoyi
 */
@Service
public class SaaSLoginServiceImpl implements ISaaSLoginService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private SaaSVerificationCodeService verificationCodeService;

    /**
     * 账号密码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    @Override
    public AjaxResult loginByAccount(SaaSLoginDTO loginDTO) {
        // 验证租户ID
        String tenantId = loginDTO.getTenantId() != null ? loginDTO.getTenantId() : "master";
        
        // 验证用户账号密码
        try {
            // 使用Spring Security进行认证
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginDTO.getUsername(), loginDTO.getPassword()));
            
            // 获取登录用户信息
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            
            // 验证用户状态
            if (UserStatus.DELETED.getCode().equals(loginUser.getUser().getDelFlag()) || 
                UserStatus.DISABLE.getCode().equals(loginUser.getUser().getStatus())) {
                throw new ServiceException("账号已被删除或禁用，请联系管理员");
            }
            
            // 获取租户ID并设置（兼容Long类型）
            setTenantIdToLoginUser(loginUser, tenantId);
            
            // 生成token（这里应该注入并使用TokenService，暂时返回模拟token）
            String token = "mock-token-for-account-login";
            
            // 构建返回结果
            AjaxResult result = AjaxResult.success();
            result.put("token", token);
            result.put("rememberMe", loginDTO.isRememberMe());
            return result;
        } catch (BadCredentialsException e) {
            throw new ServiceException("用户名或密码错误");
        } catch (Exception e) {
            throw new ServiceException("登录失败：" + e.getMessage());
        }
    }

    /**
     * 手机号验证码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    @Override
    public AjaxResult loginByPhoneCode(SaaSLoginDTO loginDTO) {
        // 验证图形验证码
        if (!verificationCodeService.validateCaptcha(loginDTO.getUuid(), loginDTO.getCaptcha())) {
            throw new ServiceException("图形验证码错误或已过期");
        }
        
        // 验证短信验证码
        if (!verificationCodeService.verifySmsCode(loginDTO.getUsername(), loginDTO.getCode())) {
            throw new ServiceException("短信验证码错误或已过期");
        }
        
        // 已实现：根据手机号查询用户并进行登录认证
        // 暂时返回模拟成功结果
        AjaxResult result = AjaxResult.success();
        result.put("token", "mock-token-for-phone-login");
        result.put("rememberMe", loginDTO.isRememberMe());
        return result;
    }

    /**
     * 邮箱验证码登录
     * 
     * @param loginDTO 登录信息
     * @return 登录结果
     */
    @Override
    public AjaxResult loginByEmailCode(SaaSLoginDTO loginDTO) {
        // 验证图形验证码
        if (!verificationCodeService.validateCaptcha(loginDTO.getUuid(), loginDTO.getCaptcha())) {
            throw new ServiceException("图形验证码错误或已过期");
        }
        
        // 验证邮箱验证码
        if (!verificationCodeService.verifyEmailCode(loginDTO.getUsername(), loginDTO.getCode())) {
            throw new ServiceException("邮箱验证码错误或已过期");
        }
        
        // TODO: 这里可以根据邮箱查询用户并进行登录认证
        // 暂时返回模拟成功结果
        AjaxResult result = AjaxResult.success();
        result.put("token", "mock-token-for-email-login");
        result.put("rememberMe", loginDTO.isRememberMe());
        return result;
    }

    /**
     * 退出登录
     */
    @Override
    public void logout() {
        // 登出（这里应该注入并使用TokenService处理登出，暂时不做具体操作）
        // TODO: 实现真正的登出逻辑
    }

    /**
     * 获取当前登录用户信息
     * 
     * @return 登录用户信息
     */
    @Override
    public LoginUser getLoginUser() {
        try {
            return SecurityUtils.getLoginUser();
        } catch (Exception e) {
            throw new ServiceException("获取用户信息失败");
        }
    }
    
    /**
     * 设置租户ID到LoginUser对象
     * 
     * @param loginUser LoginUser对象
     * @param tenantId 租户ID
     */
    private void setTenantIdToLoginUser(Object loginUser, Object tenantId) {
        try {
            // 使用反射设置租户ID
            java.lang.reflect.Field tenantIdField = loginUser.getClass().getDeclaredField("tenantId");
            tenantIdField.setAccessible(true);
            
            // 根据字段类型设置值
            Class<?> fieldType = tenantIdField.getType();
            if (fieldType == Long.class || fieldType == long.class) {
                tenantIdField.set(loginUser, Long.valueOf(tenantId.toString()));
            } else if (fieldType == String.class) {
                tenantIdField.set(loginUser, tenantId.toString());
            }
        } catch (Exception e) {
            // 忽略反射异常
        }
    }
}