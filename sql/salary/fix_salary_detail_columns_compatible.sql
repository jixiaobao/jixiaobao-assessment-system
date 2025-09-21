-- 兼容各版本MySQL的薪酬计算明细表修复脚本

-- 1. 添加create_time列（如果不存在）
SET @col_exists = (SELECT COUNT(*) 
                   FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'salary_calculate_detail' 
                   AND column_name = 'create_time');

SET @sql = IF(@col_exists = 0, 
              'ALTER TABLE salary_calculate_detail ADD COLUMN create_time datetime DEFAULT CURRENT_TIMESTAMP COMMENT ''创建时间''', 
              'SELECT ''create_time列已存在''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. 添加update_time列（如果不存在）
SET @col_exists = (SELECT COUNT(*) 
                   FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'salary_calculate_detail' 
                   AND column_name = 'update_time');

SET @sql = IF(@col_exists = 0, 
              'ALTER TABLE salary_calculate_detail ADD COLUMN update_time datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''更新时间''', 
              'SELECT ''update_time列已存在''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3. 添加error_msg列（如果不存在）
SET @col_exists = (SELECT COUNT(*) 
                   FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'salary_calculate_detail' 
                   AND column_name = 'error_msg');

SET @sql = IF(@col_exists = 0, 
              'ALTER TABLE salary_calculate_detail ADD COLUMN error_msg varchar(500) DEFAULT NULL COMMENT ''错误信息''', 
              'SELECT ''error_msg列已存在''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4. 检查并添加detail_id列（如果需要）
SET @col_exists = (SELECT COUNT(*) 
                   FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'salary_calculate_detail' 
                   AND column_name = 'detail_id');

SET @sql = IF(@col_exists = 0, 
              'ALTER TABLE salary_calculate_detail ADD COLUMN detail_id bigint(20) NOT NULL AUTO_INCREMENT COMMENT ''明细ID'' FIRST, ADD PRIMARY KEY (detail_id)', 
              'SELECT ''detail_id列已存在''');

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 5. 更新现有数据的create_time值
UPDATE salary_calculate_detail 
SET create_time = NOW() 
WHERE create_time IS NULL;

-- 6. 查询修复结果
SELECT '薪酬计算明细表修复完成！已添加缺失的列。' AS message;
SELECT '现在可以正常查看薪酬计算详情了。' AS success_message;