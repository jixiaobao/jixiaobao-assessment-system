-- 创建培训记录表的SQL脚本
CREATE TABLE IF NOT EXISTS `saas_training_record` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL COMMENT '租户ID',
  `name` varchar(50) NOT NULL COMMENT '姓名',
  `training_time` datetime NOT NULL COMMENT '培训时间',
  `training_content` varchar(500) NOT NULL COMMENT '培训内容',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='saas培训记录表';

-- 插入测试数据
INSERT INTO `saas_training_record` (`tenant_id`, `name`, `training_time`, `training_content`, `create_by`, `create_time`, `update_by`, `update_time`)
VALUES 
(1, '张三', '2024-01-15 10:00:00', '安全培训课程', 'admin', NOW(), 'admin', NOW()),
(1, '李四', '2024-01-16 14:00:00', '产品知识培训', 'admin', NOW(), 'admin', NOW()),
(1, '王五', '2024-01-17 09:30:00', '技术研讨会', 'admin', NOW(), 'admin', NOW())
ON DUPLICATE KEY UPDATE update_time = NOW();

-- 添加索引
CREATE INDEX IF NOT EXISTS `idx_tenant_created` ON `saas_training_record`(`tenant_id`, `create_time`);

-- 查询验证
SELECT * FROM `saas_training_record`;