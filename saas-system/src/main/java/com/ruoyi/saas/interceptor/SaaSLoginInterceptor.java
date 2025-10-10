package com.ruoyi.saas.interceptor;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.saas.domain.SaaSLoginRequest;
import com.ruoyi.saas.security.provider.TenantLoginAuthenticationProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * SaaS登录拦截器
 * 用于拦截登录请求，支持手机号和邮箱验证码登录
 */
@Component
public class SaaSLoginInterceptor implements HandlerInterceptor {

    @Autowired
    private TenantLoginAuthenticationProvider authenticationProvider;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 只处理登录请求
        if ("/login".equals(request.getRequestURI()) && "POST".equals(request.getMethod())) {
            // 检查是否是验证码登录请求
            String loginType = request.getParameter("loginType");
            if (StringUtils.isNotEmpty(loginType) && ("phone".equals(loginType) || "email".equals(loginType))) {
                // 处理验证码登录
                handleVerificationCodeLogin(request, response);
                return false; // 拦截请求，不再继续处理
            }
        }
        return true; // 非验证码登录请求，继续处理
    }

    /**
     * 处理验证码登录请求
     */
    private void handleVerificationCodeLogin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            // 构建登录请求对象
            SaaSLoginRequest loginRequest = new SaaSLoginRequest();
            loginRequest.setUsername(request.getParameter("username"));
            loginRequest.setSmsCode(request.getParameter("smsCode"));
            loginRequest.setLoginType(request.getParameter("loginType"));
            loginRequest.setEmail("email".equals(request.getParameter("loginType")));
            loginRequest.setRememberMe(Boolean.parseBoolean(request.getParameter("rememberMe")));

            // 调用认证提供者进行验证
            String token = authenticationProvider.authenticateByCode(
                    loginRequest.getUsername(),
                    loginRequest.getSmsCode(),
                    loginRequest.isEmail());

            // 返回登录成功结果
            AjaxResult result = AjaxResult.success();
            result.put("token", token);
            result.put("rememberMe", loginRequest.isRememberMe());
            
            // 输出响应
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter writer = response.getWriter();
            writer.write(result.toString());
            writer.flush();
            writer.close();
        } catch (Exception e) {
            // 返回错误信息
            AjaxResult errorResult = AjaxResult.error(e.getMessage());
            response.setContentType("application/json;charset=UTF-8");
            PrintWriter writer = response.getWriter();
            writer.write(errorResult.toString());
            writer.flush();
            writer.close();
        }
    }
}