-- SaaS多租户索引优化脚本
-- 创建时间：2025-05-22
-- 描述：为所有租户相关表添加必要的索引，优化查询性能

-- 1. 性能监控表（单独创建表，不与索引优化混合）
CREATE TABLE IF NOT EXISTS saas_performance_stats (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tenant_id VARCHAR(32) NOT NULL,
    query_type VARCHAR(50) NOT NULL,
    execution_time INT NOT NULL,
    record_count INT NOT NULL,
    executed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_tenant_perf (tenant_id, executed_at)
) ENGINE=InnoDB COMMENT='SaaS性能监控表';

-- 2. 业务数据表索引优化（添加IF NOT EXISTS避免重复创建）
-- saas_training_record表索引
CREATE INDEX IF NOT EXISTS idx_tenant_created ON saas_training_record(tenant_id, create_time);
CREATE INDEX IF NOT EXISTS idx_tenant_status ON saas_training_record(tenant_id, status);

-- 3. 系统表索引优化（注意：需要先确保这些表有tenant_id字段）
-- 为sys_user表添加租户索引
CREATE INDEX IF NOT EXISTS idx_tenant_user ON sys_user(tenant_id, user_name);

-- 为sys_dept表添加租户索引
CREATE INDEX IF NOT EXISTS idx_tenant_dept ON sys_dept(tenant_id, parent_id, dept_id);

-- 为sys_role表添加租户索引
CREATE INDEX IF NOT EXISTS idx_tenant_role ON sys_role(tenant_id, role_key);

-- 为sys_menu表添加租户索引
CREATE INDEX IF NOT EXISTS idx_tenant_menu ON sys_menu(tenant_id, parent_id, menu_id);

-- 4. SaaS租户相关表索引优化
-- 为saas_tenant_extension表添加额外索引
CREATE INDEX IF NOT EXISTS idx_tenant_status_ext ON saas_tenant_extension(tenant_id, status);
CREATE INDEX IF NOT EXISTS idx_tenant_expire ON saas_tenant_extension(tenant_id, expire_time);

-- 为saas_tenant_user表添加额外索引
CREATE INDEX IF NOT EXISTS idx_tenant_user_type ON saas_tenant_user(tenant_id, user_type);
CREATE INDEX IF NOT EXISTS idx_user_tenant ON saas_tenant_user(user_id, tenant_id);

-- 5. 索引使用情况监控视图（添加IF NOT EXISTS）
CREATE OR REPLACE VIEW v_saas_index_stats AS
SELECT 
    table_schema,
    table_name,
    index_name,
    seq_in_index,
    column_name,
    cardinality
FROM 
    information_schema.statistics
WHERE 
    table_schema NOT IN ('mysql', 'information_schema', 'performance_schema', 'sys')
    AND (table_name LIKE 'sys_%' OR table_name LIKE 'saas_%')
ORDER BY 
    table_schema, table_name, seq_in_index;

-- 验证语句
SELECT '索引优化脚本执行成功' AS message;