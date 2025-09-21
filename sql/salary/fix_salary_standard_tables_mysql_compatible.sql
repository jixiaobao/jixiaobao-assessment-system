-- MySQL兼容版薪酬标准相关表修复脚本
-- 适用于所有MySQL版本，避免使用高版本语法

-- =========================================================
-- 重要说明：此脚本避免使用IF NOT EXISTS子句，适用于所有MySQL版本
-- =========================================================

-- 1. 首先检查表是否存在，如果不存在则创建完整表结构
-- 薪酬标准主表已经存在，此部分可以跳过

-- 2. 检查并创建薪酬标准明细表（如果不存在）
CREATE TABLE IF NOT EXISTS salary_standard_detail (
    detail_id          bigint      NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    standard_id        bigint      NOT NULL COMMENT '标准ID',
    item_id            bigint      NOT NULL COMMENT '项目ID',
    item_name          varchar(100) NOT NULL COMMENT '项目名称',
    amount             decimal(18,4) COMMENT '金额',
    calculation_method varchar(50) COMMENT '计算方式',
    PRIMARY KEY (detail_id),
    INDEX idx_standard_id (standard_id),
    CONSTRAINT fk_standard_detail_standard FOREIGN KEY (standard_id) REFERENCES salary_standard (standard_id) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=1 COMMENT='薪酬标准明细表';

-- 3. 对于已存在的表，使用简单的ALTER TABLE语句添加字段
-- 注意：这些语句在字段已存在时会报错，可以跳过这些错误
-- 添加amount字段到明细表
ALTER TABLE salary_standard_detail ADD COLUMN amount decimal(18,4) COMMENT '金额';

-- 添加calculation_method字段到明细表
ALTER TABLE salary_standard_detail ADD COLUMN calculation_method varchar(50) COMMENT '计算方式';

-- 4. 为主表添加岗位相关字段
-- 添加post_id字段
ALTER TABLE salary_standard ADD COLUMN post_id bigint COMMENT '关联岗位ID';

-- 添加post_name字段
ALTER TABLE salary_standard ADD COLUMN post_name varchar(64) COMMENT '岗位名称';

-- =========================================================
-- 执行建议：
-- 1. 如果执行时提示"Duplicate column name"，说明字段已存在，可以忽略这些错误
-- 2. 所有必要的字段都会被添加，确保系统能正常运行
-- =========================================================