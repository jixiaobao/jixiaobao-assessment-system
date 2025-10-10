-- 创建租户数据导出任务表
CREATE TABLE IF NOT EXISTS `saas_data_export_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `tenant_id` bigint(20) NOT NULL COMMENT '租户ID',
  `request_id` varchar(100) NOT NULL COMMENT '请求ID',
  `status` varchar(20) NOT NULL COMMENT '任务状态：PENDING,IN_PROGRESS,COMPLETED,FAILED',
  `download_url` varchar(500) DEFAULT NULL COMMENT '下载链接',
  `error_message` text COMMENT '错误信息',
  `export_type` varchar(50) DEFAULT NULL COMMENT '导出类型',
  `data_count` bigint(20) DEFAULT 0 COMMENT '导出数据量',
  `file_size` bigint(20) DEFAULT 0 COMMENT '文件大小(字节)',
  `created_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE,
  KEY `idx_request_id` (`request_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户数据导出任务表';

-- 创建导出审计日志表
CREATE TABLE IF NOT EXISTS `saas_export_audit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `tenant_id` bigint(20) NOT NULL COMMENT '租户ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `operation_type` varchar(50) NOT NULL COMMENT '操作类型',
  `data_type` varchar(100) DEFAULT NULL COMMENT '数据类型',
  `request_params` text COMMENT '请求参数',
  `success` tinyint(1) NOT NULL COMMENT '是否成功',
  `error_message` text COMMENT '错误信息',
  `ip_address` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` text COMMENT '用户代理',
  `export_count` bigint(20) DEFAULT 0 COMMENT '导出数据量',
  `created_at` datetime NOT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_created_at` (`created_at`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='导出审计日志表';

-- 验证查询
-- SELECT * FROM saas_data_export_task;
-- SELECT * FROM saas_export_audit_log;