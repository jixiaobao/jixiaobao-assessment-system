-- 创建员工薪酬档案主表
drop table if exists salary_employee_files;
create table salary_employee_files (
  id bigint(20) not null auto_increment comment '主键ID',
  emp_id bigint(20) comment '员工ID',
  emp_name varchar(50) comment '员工姓名',
  dept_id bigint(20) comment '部门ID',
  dept_name varchar(100) comment '部门名称',
  standard_id bigint(20) comment '采用的薪酬标准ID',
  standard_name varchar(100) comment '薪酬标准名称',
  effective_date date comment '方案生效日期',
  expiry_date date comment '方案失效日期',
  status char(1) default '1' comment '状态（0:历史方案, 1:当前生效方案）',
  remark varchar(500) comment '备注',
  create_by varchar(64) default '' comment '创建者',
  create_time datetime comment '创建时间',
  update_by varchar(64) default '' comment '更新者',
  update_time datetime comment '更新时间',
  primary key (id)
) engine=innodb auto_increment=1 comment='员工薪酬档案主表';

-- 创建员工薪酬明细表
drop table if exists salary_employee_detail;
create table salary_employee_detail (
  detail_id bigint(20) not null auto_increment comment '明细ID',
  emp_files_id bigint(20) comment '档案主表ID',
  item_id bigint(20) comment '项目ID',
  item_name varchar(100) comment '项目名称',
  item_code varchar(50) comment '项目编码',
  item_value decimal(20,2) comment '项目值 (最终生效的金额)',
  primary key (detail_id),
  key idx_emp_files_id (emp_files_id),
  constraint fk_emp_files_id foreign key (emp_files_id) references salary_employee_files(id) on delete cascade
) engine=innodb auto_increment=1 comment='员工薪酬明细表';