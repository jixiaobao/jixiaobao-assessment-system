package com.ruoyi.saas.context;

import org.springframework.stereotype.Component;

/**
 * 用户上下文持有者
 * 用于获取当前用户的上下文信息
 */
@Component
public class UserContextHolder {
    
    /**
     * 获取当前用户ID
     * @return 当前用户ID
     */
    public String getCurrentUserId() {
        // 在实际应用中，这里应该从SecurityContext中获取当前用户ID
        // 为了简单起见，这里返回默认值
        return "anonymous_user_id";
    }
    
    /**
     * 获取当前用户名
     * @return 当前用户名
     */
    public String getCurrentUsername() {
        // 在实际应用中，这里应该从SecurityContext中获取当前用户名
        return "anonymous";
    }
    
    /**
     * 获取当前用户IP地址
     * @return 当前用户IP地址
     */
    public String getCurrentIpAddress() {
        // 在实际应用中，这里应该从请求上下文或ThreadLocal中获取IP地址
        return "127.0.0.1";
    }
    
    /**
     * 获取当前用户User-Agent
     * @return 当前用户User-Agent
     */
    public String getCurrentUserAgent() {
        // 在实际应用中，这里应该从请求上下文或ThreadLocal中获取User-Agent
        return "Mozilla/5.0 (compatible; Java Client)";
    }
}