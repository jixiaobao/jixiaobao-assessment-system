-- saas_transaction_log表 - 用于记录事务日志，跟踪系统崩溃时未完成的事务
CREATE TABLE IF NOT EXISTS saas_transaction_log (
    transaction_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '事务ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    transaction_type VARCHAR(50) NOT NULL COMMENT '事务类型: DATA_MODIFICATION配置_CHANGE',
    status VARCHAR(20) NOT NULL COMMENT '状态: IN_PROGRESSCOMPLETEDROLLED_BACK',
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    completed_time DATETIME COMMENT '完成时间',
    description VARCHAR(255) COMMENT '事务描述',
    PRIMARY KEY (transaction_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status),
    INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SaaS事务日志表';

-- saas_transaction_operations表 - 记录事务操作详情，用于回滚
CREATE TABLE IF NOT EXISTS saas_transaction_operations (
    operation_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '操作ID',
    transaction_id BIGINT NOT NULL COMMENT '事务ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型: INSERTUPDATEDELETE',
    table_name VARCHAR(100) NOT NULL COMMENT '操作的表名',
    record_id BIGINT COMMENT '记录ID',
    old_data TEXT COMMENT '操作前的数据(JSON格式)',
    new_data TEXT COMMENT '操作后的数据(JSON格式)',
    created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (operation_id),
    FOREIGN KEY (transaction_id) REFERENCES saas_transaction_log(transaction_id) ON DELETE CASCADE,
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_table_record (table_name, record_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SaaS事务操作表';

-- saas_system_status表 - 记录系统状态信息
CREATE TABLE IF NOT EXISTS saas_system_status (
    id INT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    status VARCHAR(20) NOT NULL COMMENT '系统状态: RUNNINGSTARTINGCLOSINGCLOSED',
    last_startup DATETIME COMMENT '上次启动时间',
    last_shutdown DATETIME COMMENT '上次关闭时间',
    crash_count INT DEFAULT 0 COMMENT '崩溃次数',
    last_crash_time DATETIME COMMENT '上次崩溃时间',
    current_version VARCHAR(50) COMMENT '当前系统版本',
    updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SaaS系统状态表';

-- 初始化系统状态表
INSERT INTO saas_system_status (status, current_version) 
VALUES ('RUNNING', '1.0.0') 
ON DUPLICATE KEY UPDATE status = 'RUNNING';

-- saas_tenant_config表 - 用于存储租户配置信息（如果不存在）
CREATE TABLE IF NOT EXISTS saas_tenant_config (
    config_id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
    tenant_id BIGINT NOT NULL COMMENT '租户ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    old_config_value TEXT COMMENT '旧配置值，用于回滚',
    last_transaction_id BIGINT COMMENT '最后修改的事务ID',
    updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (config_id),
    UNIQUE KEY uk_tenant_key (tenant_id, config_key),
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_last_transaction (last_transaction_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SaaS租户配置表';