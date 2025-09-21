-- 薪酬标准表版本号字段添加脚本（替代方案）
-- 此脚本提供多种方法来解决版本号字段添加失败的问题
-- 请在MySQL数据库管理工具中连接ry-vue数据库执行此脚本

-- 方法1：使用简单的ALTER TABLE语句（不使用IF NOT EXISTS）
-- 注意：如果字段已存在，此语句将报错，但可以忽略
ALTER TABLE salary_standard
ADD COLUMN version VARCHAR(50) COMMENT '版本号';

-- 如果方法1执行失败，请尝试方法2：先检查字段是否存在，再添加
-- 方法2：使用存储过程来添加字段（适用于需要条件判断的情况）
DELIMITER $$
CREATE PROCEDURE AddVersionColumnIfNotExists()
BEGIN
    DECLARE columnExists INT DEFAULT 0;
    
    -- 检查字段是否存在
    SELECT COUNT(*) INTO columnExists 
    FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = DATABASE() 
    AND TABLE_NAME = 'salary_standard' 
    AND COLUMN_NAME = 'version';
    
    -- 如果字段不存在，则添加
    IF columnExists = 0 THEN
        ALTER TABLE salary_standard
        ADD COLUMN version VARCHAR(50) COMMENT '版本号';
    END IF;
END$$
DELIMITER ;

-- 调用存储过程
CALL AddVersionColumnIfNotExists();

-- 删除存储过程（可选）
DROP PROCEDURE IF EXISTS AddVersionColumnIfNotExists;

-- 方法3：直接检查表结构，手动确认字段是否存在
-- 执行以下查询来检查表结构
-- DESCRIBE salary_standard;

-- 执行说明：
-- 1. 请确保使用正确的数据库连接信息（连接到ry-vue数据库）
-- 2. 首先尝试单独执行方法1的语句
-- 3. 如果方法1失败，尝试使用方法2的存储过程方式
-- 4. 如果仍然失败，请执行方法3的DESCRIBE语句，手动确认表结构
-- 5. 此脚本提供了多种解决方案，以适应不同的数据库环境和权限限制

-- 可能的失败原因及解决方案：
-- 1. 权限问题：确保当前数据库用户有ALTER TABLE权限
-- 2. MySQL版本问题：较旧的MySQL版本可能不支持IF NOT EXISTS子句
-- 3. 表不存在：确认salary_standard表是否存在于当前数据库中
-- 4. 语法错误：不同数据库版本的SQL语法可能略有差异