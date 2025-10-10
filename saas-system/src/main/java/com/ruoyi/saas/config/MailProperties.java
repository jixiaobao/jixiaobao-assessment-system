package com.ruoyi.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 邮件配置属性类
 * 用于读取和管理邮件相关的配置项
 * 
 * @author ruoyi
 */
@Component
@ConfigurationProperties(prefix = "spring.mail")
public class MailProperties {
    
    /**
     * 发件人邮箱地址
     */
    private String from;
    
    /**
     * 发件人名称
     */
    private String username;
    
    /**
     * SMTP服务器地址
     */
    private String host;
    
    /**
     * SMTP服务器端口
     */
    private int port;
    
    /**
     * 是否启用SSL
     */
    private boolean ssl;
    
    /**
     * 获取发件人邮箱地址
     * 
     * @return 发件人邮箱
     */
    public String getFrom() {
        return from;
    }
    
    /**
     * 设置发件人邮箱地址
     * 
     * @param from 发件人邮箱
     */
    public void setFrom(String from) {
        this.from = from;
    }
    
    /**
     * 获取发件人用户名
     * 
     * @return 用户名
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * 设置发件人用户名
     * 
     * @param username 用户名
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * 获取SMTP服务器地址
     * 
     * @return 服务器地址
     */
    public String getHost() {
        return host;
    }
    
    /**
     * 设置SMTP服务器地址
     * 
     * @param host 服务器地址
     */
    public void setHost(String host) {
        this.host = host;
    }
    
    /**
     * 获取SMTP服务器端口
     * 
     * @return 端口号
     */
    public int getPort() {
        return port;
    }
    
    /**
     * 设置SMTP服务器端口
     * 
     * @param port 端口号
     */
    public void setPort(int port) {
        this.port = port;
    }
    
    /**
     * 是否启用SSL
     * 
     * @return SSL状态
     */
    public boolean isSsl() {
        return ssl;
    }
    
    /**
     * 设置是否启用SSL
     * 
     * @param ssl SSL状态
     */
    public void setSsl(boolean ssl) {
        this.ssl = ssl;
    }
}