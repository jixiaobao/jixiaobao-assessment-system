-- 独立的多租户扩展表（不修改若依原表）
CREATE TABLE `saas_tenant_extension` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` varchar(32) NOT NULL COMMENT '租户ID',
  `company_name` varchar(200) NOT NULL COMMENT '公司名称',
  `contact_info` json DEFAULT NULL COMMENT '联系信息JSON',
  `product_type` varchar(50) DEFAULT NULL COMMENT '产品类型',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant` (`tenant_id`),
  UNIQUE KEY `uk_company` (`company_name`)
) ENGINE=InnoDB COMMENT='SaaS租户扩展表';

-- 租户-用户关联表（不修改sys_user表）
CREATE TABLE `saas_tenant_user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` varchar(32) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `user_type` varchar(20) DEFAULT 'MEMBER' COMMENT '用户类型',
  `join_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_user` (`tenant_id`,`user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB COMMENT='租户用户关联表';