-- 薪酬标准相关表完整修复脚本
-- 请根据实际需要选择执行相应的SQL语句

-- =========================================================
-- 重要说明：根据错误信息和代码分析，系统中需要两个表：
-- 1. salary_standard - 薪酬标准主表
-- 2. salary_standard_detail - 薪酬标准明细表
-- 错误发生在明细表中，缺少amount和calculation_method字段
-- =========================================================

-- 修复1：检查并创建薪酬标准明细表（如果不存在）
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

-- 修复2：如果薪酬标准明细表已存在但缺少字段，添加缺失的字段
-- 添加amount字段
ALTER TABLE salary_standard_detail
ADD COLUMN IF NOT EXISTS amount decimal(18,4) COMMENT '金额';

-- 添加calculation_method字段
ALTER TABLE salary_standard_detail
ADD COLUMN IF NOT EXISTS calculation_method varchar(50) COMMENT '计算方式';

-- 修复3：确保主表中的post_id和post_name字段（如果需要）
ALTER TABLE salary_standard
ADD COLUMN IF NOT EXISTS post_id bigint COMMENT '关联岗位ID',
ADD COLUMN IF NOT EXISTS post_name varchar(64) COMMENT '岗位名称';