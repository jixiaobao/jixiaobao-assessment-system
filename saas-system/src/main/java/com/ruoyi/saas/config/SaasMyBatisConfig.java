package com.ruoyi.saas.config;

import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;

import javax.sql.DataSource;

/**
 * SaaS系统MyBatis配置类
 * 配置saas-system模块的Mapper扫描路径
 * 
 * @author ruoyi
 */
@Configuration
@MapperScan({
    "com.ruoyi.saas.mapper",
    "com.ruoyi.saas.audit",
    "com.ruoyi.saas.compliance",
    "com.ruoyi.common.dao",
    "com.ruoyi.system.mapper",
    "com.ruoyi.quartz.mapper",
    "com.ruoyi.generator.mapper"
})
public class SaasMyBatisConfig {
    
    @Autowired
    private DataSource dataSource;
    
    @Bean
    public SqlSessionFactory sqlSessionFactory() throws Exception {
        SqlSessionFactoryBean factoryBean = new SqlSessionFactoryBean();
        factoryBean.setDataSource(dataSource);
        
        // 设置类型别名包，包含所有需要的实体类包
        factoryBean.setTypeAliasesPackage("com.ruoyi.common.core.domain,com.ruoyi.system.domain,com.ruoyi.saas.domain,com.ruoyi.quartz.domain,com.ruoyi.generator.domain");
        
        // 设置Mapper映射文件路径，同时包含原有路径和saas模块路径
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        factoryBean.setMapperLocations(resolver.getResources("classpath*:mapper/**/*.xml"));
        
        return factoryBean.getObject();
    }
    
    @Bean
    public SqlSessionTemplate sqlSessionTemplate(SqlSessionFactory sqlSessionFactory) {
        return new SqlSessionTemplate(sqlSessionFactory);
    }
}