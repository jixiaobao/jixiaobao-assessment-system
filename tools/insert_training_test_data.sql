-- 插入测试培训记录数据
INSERT INTO saas_training_record (id, tenant_id, name, training_time, training_content, create_by, create_time)
VALUES 
(1, 1, '张三', NOW(), '产品使用培训', 'admin', NOW()),
(2, 1, '李四', NOW(), '系统操作培训', 'admin', NOW()),
(3, 1, '王五', NOW(), '安全意识培训', 'admin', NOW());

-- 查询插入的数据
SELECT * FROM saas_training_record;