package com.ruoyi.saas.model;

import java.io.Serializable;
import java.util.Date;

/**
 * 租户会话信息
 * 存储多租户环境下的用户会话数据
 */
public class TenantSessionInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sessionId;      // 会话ID
    private Long userId;           // 用户ID
    private String username;       // 用户名
    private String tenantId;       // 租户ID
    private Date createTime;       // 创建时间
    private Date lastAccessTime;   // 最后访问时间
    private String ipAddr;         // IP地址
    private String userAgent;      // 用户代理

    // getter and setter methods
    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getLastAccessTime() {
        return lastAccessTime;
    }

    public void setLastAccessTime(Date lastAccessTime) {
        this.lastAccessTime = lastAccessTime;
    }

    public String getIpAddr() {
        return ipAddr;
    }

    public void setIpAddr(String ipAddr) {
        this.ipAddr = ipAddr;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }
}