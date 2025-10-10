-- 创建租户异常记录表
CREATE TABLE `saas_exception_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `tenant_id` varchar(50) NOT NULL COMMENT '租户ID',
  `exception_type` varchar(255) NOT NULL COMMENT '异常类型',
  `exception_message` text COMMENT '异常消息',
  `stack_trace` text COMMENT '异常堆栈',
  `request_url` varchar(500) DEFAULT NULL COMMENT '请求URL',
  `request_method` varchar(20) DEFAULT NULL COMMENT '请求方法',
  `request_params` text COMMENT '请求参数',
  `client_ip` varchar(50) DEFAULT NULL COMMENT '客户端IP',
  `user_agent` text COMMENT '用户代理',
  `occur_time` datetime NOT NULL COMMENT '发生时间',
  `processed` tinyint(1) DEFAULT '0' COMMENT '是否已处理(0:未处理,1:已处理)',
  `process_remark` varchar(500) DEFAULT NULL COMMENT '处理备注',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_exception_type` (`exception_type`) USING BTREE,
  KEY `idx_occur_time` (`occur_time`) USING BTREE,
  KEY `idx_processed` (`processed`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='租户异常记录表';

-- 创建异常统计视图
CREATE VIEW `vw_exception_statistics` AS
SELECT 
  tenant_id,
  COUNT(*) AS total_count,
  COUNT(DISTINCT exception_type) AS type_count,
  MAX(occur_time) AS last_occur_time,
  SUM(CASE WHEN processed = 0 THEN 1 ELSE 0 END) AS unprocessed_count
FROM saas_exception_record
GROUP BY tenant_id;

-- 创建异常类型分布视图
CREATE VIEW `vw_exception_type_distribution` AS
SELECT 
  tenant_id,
  exception_type,
  COUNT(*) AS count,
  (COUNT(*) * 100.0 / SUM(COUNT(*)) OVER (PARTITION BY tenant_id)) AS percentage
FROM saas_exception_record
GROUP BY tenant_id, exception_type
ORDER BY tenant_id, count DESC;

-- 创建异常趋势视图
CREATE VIEW `vw_exception_trend` AS
SELECT 
  tenant_id,
  DATE_FORMAT(occur_time, '%Y-%m-%d') AS date,
  COUNT(*) AS exception_count,
  COUNT(DISTINCT exception_type) AS distinct_type_count
FROM saas_exception_record
GROUP BY tenant_id, DATE_FORMAT(occur_time, '%Y-%m-%d')
ORDER BY tenant_id, date;