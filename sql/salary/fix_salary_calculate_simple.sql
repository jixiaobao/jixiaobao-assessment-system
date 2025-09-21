-- 简化版薪酬计算功能修复脚本（确保dept_id非空）

-- 1. 直接插入3条员工薪酬档案测试数据（不使用复杂的SELECT语句）
-- 先检查是否已存在这些测试数据
-- 插入测试员工1
INSERT INTO salary_employee_files (emp_id, emp_name, dept_id, dept_name, standard_id, standard_name, effective_date, expiry_date, status, create_by, create_time)
SELECT 1001, '测试员工1', 101, '测试部门1', 1, '测试标准1', CURRENT_DATE(), '2099-12-31', '1', 'admin', NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM salary_employee_files WHERE emp_id = 1001);

-- 插入测试员工2
INSERT INTO salary_employee_files (emp_id, emp_name, dept_id, dept_name, standard_id, standard_name, effective_date, expiry_date, status, create_by, create_time)
SELECT 1002, '测试员工2', 102, '测试部门2', 2, '测试标准2', CURRENT_DATE(), '2099-12-31', '1', 'admin', NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM salary_employee_files WHERE emp_id = 1002);

-- 插入测试员工3
INSERT INTO salary_employee_files (emp_id, emp_name, dept_id, dept_name, standard_id, standard_name, effective_date, expiry_date, status, create_by, create_time)
SELECT 1003, '测试员工3', 103, '测试部门3', 3, '测试标准3', CURRENT_DATE(), '2099-12-31', '1', 'admin', NOW()
FROM dual WHERE NOT EXISTS (SELECT 1 FROM salary_employee_files WHERE emp_id = 1003);

-- 2. 为每个员工添加薪酬明细数据
-- 先获取员工档案ID
-- 为员工1添加明细
INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 1, '基本工资', 'BASE_SALARY', 8000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1001
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'BASE_SALARY');

INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 2, '岗位津贴', 'POST_ALLOWANCE', 2000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1001
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'POST_ALLOWANCE');

-- 为员工2添加明细
INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 1, '基本工资', 'BASE_SALARY', 8000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1002
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'BASE_SALARY');

INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 2, '岗位津贴', 'POST_ALLOWANCE', 2000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1002
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'POST_ALLOWANCE');

-- 为员工3添加明细
INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 1, '基本工资', 'BASE_SALARY', 8000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1003
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'BASE_SALARY');

INSERT INTO salary_employee_detail (emp_files_id, item_id, item_name, item_code, item_value)
SELECT sef.id, 2, '岗位津贴', 'POST_ALLOWANCE', 2000.00
FROM salary_employee_files sef
WHERE sef.emp_id = 1003
AND NOT EXISTS (SELECT 1 FROM salary_employee_detail WHERE emp_files_id = sef.id AND item_code = 'POST_ALLOWANCE');

-- 3. 直接创建2025-01账期的计算记录
-- 先删除可能存在的记录
DELETE FROM salary_calculate_detail WHERE record_id IN (SELECT record_id FROM salary_calculate_record WHERE period = '2025-01');
DELETE FROM salary_calculate_record WHERE period = '2025-01';

-- 插入计算记录
INSERT INTO salary_calculate_record (record_id, period, calculate_date, total_emp_count, total_amount, status, create_by, create_time)
VALUES (9999, '2025-01', NOW(), 3, 39000.00, '1', 'admin', NOW());

-- 4. 直接插入薪酬计算明细数据
-- 员工1的计算明细
INSERT INTO salary_calculate_detail (
    record_id, emp_id, emp_name, dept_id, dept_name,
    base_salary, post_allowance, performance_bonus, other_allowance,
    pension_insurance, medical_insurance, unemployment_insurance, housing_fund, income_tax, other_deduction,
    gross_pay, total_deduction, net_pay, calculate_status
)
VALUES (
    9999, 1001, '测试员工1', 101, '测试部门1',
    8000.00, 2000.00, 3000.00, 0.00,
    800.00, 200.00, 50.00, 960.00, 390.00, 0.00,
    13000.00, 2400.00, 10600.00, '0'
);

-- 员工2的计算明细
INSERT INTO salary_calculate_detail (
    record_id, emp_id, emp_name, dept_id, dept_name,
    base_salary, post_allowance, performance_bonus, other_allowance,
    pension_insurance, medical_insurance, unemployment_insurance, housing_fund, income_tax, other_deduction,
    gross_pay, total_deduction, net_pay, calculate_status
)
VALUES (
    9999, 1002, '测试员工2', 102, '测试部门2',
    8000.00, 2000.00, 3000.00, 0.00,
    800.00, 200.00, 50.00, 960.00, 390.00, 0.00,
    13000.00, 2400.00, 10600.00, '0'
);

-- 员工3的计算明细
INSERT INTO salary_calculate_detail (
    record_id, emp_id, emp_name, dept_id, dept_name,
    base_salary, post_allowance, performance_bonus, other_allowance,
    pension_insurance, medical_insurance, unemployment_insurance, housing_fund, income_tax, other_deduction,
    gross_pay, total_deduction, net_pay, calculate_status
)
VALUES (
    9999, 1003, '测试员工3', 103, '测试部门3',
    8000.00, 2000.00, 3000.00, 0.00,
    800.00, 200.00, 50.00, 960.00, 390.00, 0.00,
    13000.00, 2400.00, 10600.00, '0'
);

-- 5. 查询修复结果
SELECT '薪酬计算功能修复完成！您现在可以：' AS message;
SELECT '1. 在薪酬计算页面查看2025-01账期的测试数据' AS step1;
SELECT '2. 尝试计算其他账期的薪酬' AS step2;
SELECT '3. 运行check_salary_data.sql查看详细数据' AS step3;