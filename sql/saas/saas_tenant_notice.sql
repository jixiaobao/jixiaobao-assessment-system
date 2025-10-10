-- 创建租户公告表
CREATE TABLE IF NOT EXISTS `saas_tenant_notice` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` varchar(200) NOT NULL COMMENT '公告标题',
  `content` longtext COMMENT '公告内容',
  `tenant_id` bigint(20) NOT NULL COMMENT '租户ID',
  `is_read` tinyint(1) DEFAULT 0 COMMENT '是否已读(0:未读,1:已读)',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_tenant_id` (`tenant_id`) USING BTREE,
  KEY `idx_tenant_read` (`tenant_id`, `is_read`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户公告表';

-- 验证查询
-- SELECT * FROM saas_tenant_notice;