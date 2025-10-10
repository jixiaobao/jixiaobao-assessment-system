package com.ruoyi.saas.constant;

/**
 * SaaS模块常量定义
 * 用于SaaS多租户功能的常量配置
 */
public class SaaSConstants {
    
    /**
     * 邮箱验证码Redis键前缀
     */
    public static final String EMAIL_CODE_KEY = "saas:email:code:";
    
    /**
     * 邮箱验证码尝试次数Redis键前缀
     */
    public static final String EMAIL_ATTEMPTS_KEY = "saas:email:attempts:";
    
    /**
     * 租户速率限制Redis键前缀
     */
    public static final String EMAIL_RATE_LIMIT_KEY = "saas:email:rate:";
    
    /**
     * 系统租户ID
     */
    public static final String SYSTEM_TENANT_ID = "system";
    
    /**
     * 租户状态：待审核
     */
    public static final String TENANT_STATUS_PENDING = "0";
    
    /**
     * 租户状态：正常
     */
    public static final String TENANT_STATUS_NORMAL = "1";
    
    /**
     * 租户状态：禁用
     */
    public static final String TENANT_STATUS_DISABLED = "2";
    
    /**
     * 租户状态：过期
     */
    public static final String TENANT_STATUS_EXPIRED = "3";
    
    /**
     * 默认租户ID参数名
     */
    public static final String DEFAULT_TENANT_ID_PARAM = "tenantId";
    
    /**
     * 默认租户ID请求头
     */
    public static final String DEFAULT_TENANT_ID_HEADER = "X-Tenant-Id";
}