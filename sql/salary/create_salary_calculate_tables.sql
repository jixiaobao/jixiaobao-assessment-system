-- 创建薪酬计算记录表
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

-- 创建薪酬计算明细表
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
  primary key (detail_id),
  key idx_record_id (record_id),
  key idx_emp_id (emp_id),
  constraint fk_record_id foreign key (record_id) references salary_calculate_record(record_id) on delete cascade
) engine=innodb auto_increment=1 comment='薪酬计算明细表';