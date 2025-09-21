-- 薪酬计算模块核心脚本
-- 此脚本包含薪酬计算模块的所有核心功能和表结构

-- ==========================================
-- 1. 创建薪酬计算记录表
-- ==========================================
-- 记录每次薪酬核算的汇总信息
drop table if exists salary_calculate_record;
create table salary_calculate_record (
  record_id bigint(20) not null auto_increment comment '记录ID',
  period char(7) not null comment '账期（YYYY-MM，如2023-10）',
  calculate_date datetime not null comment '计算执行时间',
  total_emp_count int(11) not null default 0 comment '核算总人数',
  total_amount decimal(15,2) not null default 0.00 comment '应发总金额',
  status char(1) not null default '0' comment '状态：0=计算中，1=计算完成，2=已审核，3=已发放',
  remark varchar(500) comment '备注',
  create_by varchar(64) not null default '' comment '创建者',
  create_time datetime not null comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  primary key (record_id),
  unique key uk_period (period)
) engine=innodb auto_increment=1 comment='薪酬计算记录表';

-- ==========================================
-- 2. 创建薪酬计算明细表
-- ==========================================
-- 存储每个员工的薪酬计算明细
-- 包含了用户特别关注的unemployment_insurance(失业保险)字段
-- 以及完整的薪酬项目：基本工资、岗位津贴、绩效奖金等
-- 还有扣款项目：养老保险、医疗保险、失业保险、住房公积金、个税等
-- 以及最终计算结果：应发合计、扣款合计、实发金额
drop table if exists salary_calculate_detail;
create table salary_calculate_detail (
  detail_id bigint(20) not null auto_increment comment '明细ID',
  record_id bigint(20) not null comment '关联汇总记录ID',
  emp_id bigint(20) not null comment '员工ID',
  emp_name varchar(50) not null comment '员工姓名',
  dept_id bigint(20) not null comment '部门ID',
  dept_name varchar(50) not null comment '部门名称',
  base_salary decimal(15,2) default 0.00 comment '基本工资',
  post_allowance decimal(15,2) default 0.00 comment '岗位津贴',
  performance_bonus decimal(15,2) default 0.00 comment '绩效奖金',
  other_allowance decimal(15,2) default 0.00 comment '其他补贴',
  pension_insurance decimal(15,2) default 0.00 comment '养老保险',
  medical_insurance decimal(15,2) default 0.00 comment '医疗保险',
  unemployment_insurance decimal(15,2) default 0.00 comment '失业保险',
  housing_fund decimal(15,2) default 0.00 comment '住房公积金',
  income_tax decimal(15,2) default 0.00 comment '个税',
  other_deduction decimal(15,2) default 0.00 comment '其他扣款',
  gross_pay decimal(15,2) not null default 0.00 comment '应发合计',
  total_deduction decimal(15,2) not null default 0.00 comment '扣款合计',
  net_pay decimal(15,2) not null default 0.00 comment '实发金额',
  calculate_status char(1) not null default '0' comment '计算状态：0=成功，1=失败',
  error_msg varchar(500) comment '计算失败的错误信息',
  create_time datetime default current_timestamp comment '创建时间',
  update_time datetime comment '更新时间',
  primary key (detail_id),
  key idx_record_id (record_id),
  key idx_emp_id (emp_id),
  constraint fk_record_id foreign key (record_id) references salary_calculate_record(record_id) on delete cascade
) engine=innodb auto_increment=1 comment='薪酬计算明细表';

-- ==========================================
-- 3. 插入测试数据
-- ==========================================
-- 插入测试账期记录
insert into salary_calculate_record (period, calculate_date, total_emp_count, total_amount, status, create_by, create_time)
values ('2025-01', now(), 3, 30000.00, 1, 'admin', now());

-- 获取刚插入的记录ID
set @last_record_id = last_insert_id();

-- 插入测试员工薪酬明细
insert into salary_calculate_detail (
  record_id, emp_id, emp_name, dept_id, dept_name, 
  base_salary, post_allowance, performance_bonus, other_allowance,
  pension_insurance, medical_insurance, unemployment_insurance, housing_fund, income_tax, other_deduction,
  gross_pay, total_deduction, net_pay
) values
(@last_record_id, 1001, '张三', 101, '技术部', 
  8000.00, 2000.00, 3000.00, 500.00, 
  960.00, 240.00, 120.00, 960.00, 300.00, 0.00, 
  13500.00, 2580.00, 10920.00),
(@last_record_id, 1002, '李四', 102, '市场部', 
  7000.00, 1800.00, 2500.00, 400.00, 
  840.00, 210.00, 105.00, 840.00, 200.00, 0.00, 
  11700.00, 2195.00, 9505.00),
(@last_record_id, 1003, '王五', 103, '财务部', 
  6000.00, 1500.00, 2000.00, 300.00, 
  720.00, 180.00, 90.00, 720.00, 150.00, 0.00, 
  9800.00, 1860.00, 7940.00);

-- ==========================================
-- 4. 查询示例
-- ==========================================
-- 查询账期记录
select * from salary_calculate_record where period = '2025-01';

-- 查询员工薪酬明细（包含用户特别关注的unemployment_insurance字段）
select 
  emp_name, dept_name, 
  base_salary, post_allowance, performance_bonus, gross_pay,
  pension_insurance, medical_insurance, unemployment_insurance, housing_fund, income_tax, total_deduction,
  net_pay
from salary_calculate_detail 
where record_id = @last_record_id;

-- 查询失业保险扣款统计
select sum(unemployment_insurance) as total_unemployment_insurance_deduction
from salary_calculate_detail 
where record_id = @last_record_id;

-- ==========================================
-- 5. 索引优化
-- ==========================================
-- 为常用查询字段添加索引
alter table salary_calculate_detail add index idx_dept_id (dept_id);
alter table salary_calculate_detail add index idx_calculate_status (calculate_status);

-- ==========================================
-- 完成提示
-- ==========================================
-- 执行完成后，可以在系统中查看2025-01账期的薪酬计算结果
-- 包含完整的薪酬项目明细和失业保险等扣款信息
-- 此脚本可用于测试薪酬计算模块的基本功能和数据展示