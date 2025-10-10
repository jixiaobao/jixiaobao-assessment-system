package com.ruoyi.saas.generator;

/**
 * 租户ID生成器接口
 * 定义租户ID生成的标准方法
 * 
 * @author ruoyi
 */
public interface TenantIdGenerator {
    /**
     * 生成租户ID
     * @param companyName 公司名称，用于生成租户ID的基础信息
     * @return 生成的租户ID
     */
    String generateTenantId(String companyName);
}