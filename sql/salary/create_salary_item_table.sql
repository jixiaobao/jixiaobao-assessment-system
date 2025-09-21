-- 创建薪酬项目表
drop table if exists salary__item;
create table salary__item (
  item_id           bigint(20)      not null auto_increment    comment '项目ID',
  item_name         varchar(100)    not null                   comment '项目名称',
  item_code         varchar(100)    not null                   comment '项目代码',
  calculation_method varchar(200)   default ''                 comment '计算方式',
  is_taxable        char(1)         default '0'                comment '是否计税（0否 1是）',
  is_deduction      char(1)         default '0'                comment '是否扣除项（0否 1是）',
  item_type         varchar(50)     default ''                 comment '项目类型',
  status            char(1)         default '0'                comment '状态（0正常 1停用）',
  create_by         varchar(64)     default ''                 comment '创建者',
  create_time       datetime                                   comment '创建时间',
  update_by         varchar(64)     default ''                 comment '更新者',
  update_time       datetime                                   comment '更新时间',
  remark            varchar(500)    default null               comment '备注',
  primary key (item_id)
) engine=innodb comment = '薪酬项目表';