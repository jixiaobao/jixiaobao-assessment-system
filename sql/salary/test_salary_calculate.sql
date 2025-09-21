-- 薪酬计算功能测试脚本
-- 此脚本用于快速测试薪酬计算模块的基本功能

-- 查询薪酬计算记录表
explain select * from salary_calculate_record;

-- 查询最新的薪酬计算记录
select * from salary_calculate_record order by record_id desc limit 1;

-- 查询薪酬计算明细
explain select * from salary_calculate_detail;

-- 查询特定记录的明细
sets @record_id = (select max(record_id) from salary_calculate_record);
select * from salary_calculate_detail where record_id = @record_id;

-- 查询员工薪酬档案
explain select * from salary_employee_files where status = 1;

-- 查询员工薪酬明细
explain select * from salary_employee_detail;

-- 检查关键索引
explain select * from salary_calculate_detail where emp_id = 1;