package com.ruoyi.saas.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 租户数据过滤注解
 * 用于标记需要进行租户数据隔离的方法
 * 
 * @author ruoyi
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface TenantDataFilter {
    /**
     * 是否忽略租户过滤
     */
    boolean ignore() default false;
    
    /**
     * 租户ID字段名称
     */
    String tenantIdField() default "tenant_id";
}