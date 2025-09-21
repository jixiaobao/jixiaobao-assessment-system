-- 创建薪酬标准主表
drop table if exists salary_standard;
create table salary_standard
(
    standard_id     bigint      not null auto_increment comment '标准ID',
    standard_name   varchar(100) not null comment '标准名称',
    version         varchar(50) comment '版本号',
    effective_date  date comment '生效日期',
    expire_date     date comment '失效日期',
    status          char(1) default '0' comment '状态（0正常 1停用）',
    remark          varchar(500) comment '备注',
    create_by       varchar(64) default '' comment '创建者',
    create_time     datetime comment '创建时间',
    update_by       varchar(64) default '' comment '更新者',
    update_time     datetime comment '更新时间',
    primary key (standard_id),
    unique index uk_standard_name (standard_name)
) engine=innodb auto_increment=1 comment='薪酬标准主表';

-- 创建薪酬标准明细表
drop table if exists salary_standard_detail;
create table salary_standard_detail
(
    detail_id          bigint      not null auto_increment comment '明细ID',
    standard_id        bigint      not null comment '标准ID',
    item_id            bigint      not null comment '项目ID',
    item_name          varchar(100) not null comment '项目名称',
    amount             decimal(18,4) comment '金额',
    calculation_method varchar(50) comment '计算方式',
    primary key (detail_id),
    index idx_standard_id (standard_id),
    constraint fk_standard_detail_standard foreign key (standard_id) references salary_standard (standard_id) on delete cascade
) engine=innodb auto_increment=1 comment='薪酬标准明细表';

-- 插入示例数据
insert into salary_standard (standard_name, version, effective_date, status, remark, create_by, create_time)
values 
('测试薪酬标准1', 'V1.0.1', now(), 0, '这是测试薪酬标准1', 'admin', now()),
('测试薪酬标准2', 'V1.0.2', now(), 1, '这是测试薪酬标准2', 'admin', now()),
('测试薪酬标准3', 'V1.0.3', now(), 0, '这是测试薪酬标准3', 'admin', now());

-- 插入示例明细数据
insert into salary_standard_detail (standard_id, item_id, item_name, amount, calculation_method)
values 
(1, 1, '基本工资', 5000.00, '固定金额'),
(1, 2, '绩效工资', 3000.00, '固定金额'),
(1, 3, '奖金', 2000.00, '固定金额'),
(2, 1, '基本工资', 6000.00, '固定金额'),
(2, 2, '绩效工资', 3500.00, '固定金额'),
(2, 4, '住房补贴', 1500.00, '固定金额'),
(3, 1, '基本工资', 5500.00, '固定金额'),
(3, 3, '奖金', 2500.00, '固定金额'),
(3, 5, '交通补贴', 500.00, '固定金额');