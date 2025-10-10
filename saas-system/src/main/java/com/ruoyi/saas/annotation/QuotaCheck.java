package com.ruoyi.saas.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 配额检查注解 - 用于标记需要进行资源配额检查的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface QuotaCheck {
    
    /**
     * 资源类型 - 必须指定
     */
    String resourceType();
    
    /**
     * 是否需要回滚 - 默认需要
     */
    boolean rollback() default true;
    
    /**
     * 资源使用量增量 - 默认1，可以通过表达式动态计算
     */
    String incrementExpression() default "1";
}