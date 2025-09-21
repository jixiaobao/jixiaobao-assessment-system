-- 查询员工薪酬档案主表数据
SELECT * FROM salary_employee_files;

-- 查询员工薪酬明细数据
SELECT 
    sef.id AS files_id,
    sef.emp_name,
    sed.item_name,
    sed.item_code,
    sed.item_value 
FROM 
    salary_employee_detail sed 
LEFT JOIN 
    salary_employee_files sef ON sed.emp_files_id = sef.id
ORDER BY 
    sef.id, sed.item_code;

-- 检查薪酬计算记录表是否有数据
SELECT * FROM salary_calculate_record;

-- 检查薪酬计算明细表是否有数据
SELECT * FROM salary_calculate_detail;