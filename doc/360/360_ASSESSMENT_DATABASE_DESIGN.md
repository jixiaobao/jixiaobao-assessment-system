# 360度绩效考评系统数据库设计文档

## 1. 数据库概述
本文档详细描述360度绩效考评系统的数据库设计，包括数据表结构、字段定义、表关系等。系统采用MySQL数据库，基于若依框架的设计模式进行扩展。所有数据库表和字段命名遵循360_前缀规范。

## 2. 数据库表结构设计

### 2.1 评估方案表（360_assessment_plan）
```sql
CREATE TABLE `360_assessment_plan` (
  `plan_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '方案ID',
  `plan_name` varchar(100) NOT NULL COMMENT '方案名称',
  `description` text COMMENT '方案描述',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`plan_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='360度评估方案';
```

### 2.2 评价关系表（360_assessment_relation）
```sql
CREATE TABLE `360_assessment_relation` (
  `relation_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '关系ID',
  `plan_id` bigint(20) NOT NULL COMMENT '方案ID',
  `evaluator_id` bigint(20) NOT NULL COMMENT '评价人用户ID',
  `evaluatee_id` bigint(20) NOT NULL COMMENT '被评价人用户ID',
  `relation_type` varchar(20) DEFAULT NULL COMMENT '关系类型（上级、同级、下级、自评等）',
  `weight` decimal(5,2) DEFAULT NULL COMMENT '权重（百分比）',
  `status` char(1) DEFAULT '0' COMMENT '状态（0正常 1停用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`relation_id`),
  KEY `idx_plan_id` (`plan_id`),
  KEY `idx_evaluator_id` (`evaluator_id`),
  KEY `idx_evaluatee_id` (`evaluatee_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='评价关系';
```

### 2.3 问卷模板表（360_questionnaire_template）
```sql
CREATE TABLE `360_questionnaire_template` (
  `template_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `template_name` varchar(100) NOT NULL COMMENT '模板名称',
  `description` text COMMENT '模板描述',
  `is_default` char(1) DEFAULT '0' COMMENT '是否默认模板（0否 1是）',
  `apply_scope` varchar(100) DEFAULT NULL COMMENT '适用范围（如：管理岗位、技术岗位等）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='问卷模板';
```

### 2.4 问卷维度表（360_questionnaire_dimension）
```sql
CREATE TABLE `360_questionnaire_dimension` (
  `dimension_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '维度ID',
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `parent_id` bigint(20) DEFAULT 0 COMMENT '父维度ID（0表示一级维度）',
  `dimension_name` varchar(100) NOT NULL COMMENT '维度名称',
  `weight` decimal(5,2) DEFAULT NULL COMMENT '维度权重',
  `sort_order` int(4) DEFAULT 0 COMMENT '排序号',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`dimension_id`),
  KEY `idx_template_id` (`template_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='问卷维度';
```

### 2.5 问题表（360_question）
```sql
CREATE TABLE `360_question` (
  `question_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '问题ID',
  `dimension_id` bigint(20) NOT NULL COMMENT '维度ID',
  `question_content` text NOT NULL COMMENT '问题内容',
  `question_type` varchar(20) NOT NULL COMMENT '问题类型（评分题、单选题、多选题、开放题等）',
  `score_min` int(4) DEFAULT NULL COMMENT '最低分数（适用于评分题）',
  `score_max` int(4) DEFAULT NULL COMMENT '最高分数（适用于评分题）',
  `sort_order` int(4) DEFAULT 0 COMMENT '排序号',
  `required` char(1) DEFAULT '1' COMMENT '是否必填（0否 1是）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`question_id`),
  KEY `idx_dimension_id` (`dimension_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='问题';
```

### 2.6 选项表（360_option）
```sql
CREATE TABLE `360_option` (
  `option_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '选项ID',
  `question_id` bigint(20) NOT NULL COMMENT '问题ID',
  `option_content` varchar(255) NOT NULL COMMENT '选项内容',
  `option_value` varchar(100) DEFAULT NULL COMMENT '选项值（如分数、编码等）',
  `sort_order` int(4) DEFAULT 0 COMMENT '排序号',
  PRIMARY KEY (`option_id`),
  KEY `idx_question_id` (`question_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='选项';
```

### 2.7 评估任务表（360_assessment_task）
```sql
CREATE TABLE `360_assessment_task` (
  `task_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_name` varchar(100) NOT NULL COMMENT '任务名称',
  `plan_id` bigint(20) NOT NULL COMMENT '方案ID',
  `template_id` bigint(20) NOT NULL COMMENT '问卷模板ID',
  `start_time` datetime DEFAULT NULL COMMENT '开始时间',
  `end_time` datetime DEFAULT NULL COMMENT '结束时间',
  `status` varchar(20) DEFAULT '0' COMMENT '任务状态（0未开始 1进行中 2已结束 3已暂停）',
  `remind_rule` text COMMENT '提醒规则（JSON格式）',
  `distribution_method` varchar(200) DEFAULT NULL COMMENT '发放方式（短信、邮件、钉钉、企业微信等）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`task_id`),
  KEY `idx_plan_id` (`plan_id`),
  KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='评估任务';
```

### 2.8 任务参与人表（360_task_participant）
```sql
CREATE TABLE `360_task_participant` (
  `participant_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '参与人ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `participant_type` varchar(20) NOT NULL COMMENT '参与人类型（evaluator评价人、evaluatee被评价人）',
  `status` varchar(20) DEFAULT '0' COMMENT '状态（0未完成 1已完成）',
  `complete_time` datetime DEFAULT NULL COMMENT '完成时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`participant_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='任务参与人';
```

### 2.9 答卷记录表（360_assessment_record）
```sql
CREATE TABLE `360_assessment_record` (
  `record_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `evaluator_id` bigint(20) NOT NULL COMMENT '评价人用户ID',
  `evaluatee_id` bigint(20) NOT NULL COMMENT '被评价人用户ID',
  `total_score` decimal(10,2) DEFAULT NULL COMMENT '总得分',
  `status` varchar(20) DEFAULT '0' COMMENT '状态（0未提交 1已提交）',
  `submit_time` datetime DEFAULT NULL COMMENT '提交时间',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`record_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_evaluator_id` (`evaluator_id`),
  KEY `idx_evaluatee_id` (`evaluatee_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='答卷记录';
```

### 2.10 答题详情表（360_answer_detail）
```sql
CREATE TABLE `360_answer_detail` (
  `detail_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '详情ID',
  `record_id` bigint(20) NOT NULL COMMENT '记录ID',
  `question_id` bigint(20) NOT NULL COMMENT '问题ID',
  `option_id` bigint(20) DEFAULT NULL COMMENT '选项ID（适用于选择题）',
  `score` decimal(5,2) DEFAULT NULL COMMENT '得分（适用于评分题）',
  `text_answer` text COMMENT '文本答案（适用于开放题）',
  PRIMARY KEY (`detail_id`),
  KEY `idx_record_id` (`record_id`),
  KEY `idx_question_id` (`question_id`),
  KEY `idx_option_id` (`option_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='答题详情';
```

### 2.11 评估报告表（360_assessment_report）
```sql
CREATE TABLE `360_assessment_report` (
  `report_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '报告ID',
  `task_id` bigint(20) NOT NULL COMMENT '任务ID',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID（个人报告）',
  `dept_id` bigint(20) DEFAULT NULL COMMENT '部门ID（部门报告）',
  `report_type` varchar(20) NOT NULL COMMENT '报告类型（个人报告、部门报告等）',
  `report_content` longtext COMMENT '报告内容（JSON格式）',
  `ai_analysis` longtext COMMENT 'AI分析结果',
  `ai_suggestion` longtext COMMENT 'AI建议',
  `generate_time` datetime DEFAULT NULL COMMENT '生成时间',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`report_id`),
  KEY `idx_task_id` (`task_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='评估报告';
```

### 2.12 系统配置表（360_system_config）
```sql
CREATE TABLE `360_system_config` (
  `config_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_name` varchar(100) NOT NULL COMMENT '配置名称',
  `config_key` varchar(100) NOT NULL COMMENT '配置键名',
  `config_value` text COMMENT '配置值',
  `config_type` varchar(20) DEFAULT 'STRING' COMMENT '配置类型（STRING、NUMBER、BOOLEAN等）',
  `is_system` char(1) DEFAULT '0' COMMENT '是否系统配置（0否 1是）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`config_id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='系统配置';
```

## 3. 表关系图

```
360_assessment_plan (方案) 1 -- N 360_assessment_relation (评价关系)
360_assessment_plan (方案) 1 -- N 360_assessment_task (评估任务)
360_questionnaire_template (问卷模板) 1 -- N 360_questionnaire_dimension (问卷维度)
360_questionnaire_dimension (问卷维度) 1 -- N 360_questionnaire_dimension (子维度)
360_questionnaire_dimension (问卷维度) 1 -- N 360_question (问题)
360_question (问题) 1 -- N 360_option (选项)
360_assessment_task (评估任务) 1 -- N 360_task_participant (任务参与人)
360_assessment_task (评估任务) 1 -- N 360_assessment_record (答卷记录)
360_assessment_record (答卷记录) 1 -- N 360_answer_detail (答题详情)
360_assessment_task (评估任务) 1 -- N 360_assessment_report (评估报告)
SysUser (用户) N -- N 360_assessment_relation (评价关系)
SysUser (用户) N -- N 360_task_participant (任务参与人)
SysUser (用户) N -- N 360_assessment_record (答卷记录)
SysUser (用户) N -- N 360_assessment_report (评估报告)
SysDept (部门) N -- N 360_assessment_report (评估报告)
```

## 4. 索引设计
为提高查询性能，在以下关键字段上建立索引：
- 360_assessment_relation: plan_id, evaluator_id, evaluatee_id
- 360_questionnaire_dimension: template_id, parent_id
- 360_question: dimension_id
- 360_option: question_id
- 360_assessment_task: plan_id, template_id
- 360_task_participant: task_id, user_id
- 360_assessment_record: task_id, evaluator_id, evaluatee_id
- 360_answer_detail: record_id, question_id, option_id
- 360_assessment_report: task_id, user_id, dept_id
- 360_system_config: config_key (唯一索引)

## 5. 数据安全与隐私保护
- 所有涉及用户个人信息的字段进行适当加密或脱敏处理
- 严格控制数据访问权限，确保只有授权用户才能访问相关数据
- 评价数据进行匿名化处理，特别是下级评价上级等敏感场景
- 定期进行数据备份，确保数据安全

## 6. 扩展性考虑
- 设计支持多租户架构，所有核心表可根据需要添加tenant_id字段
- 支持动态添加自定义字段，以满足不同客户的特殊需求
- 设计标准API接口，便于与其他系统进行集成
- 数据库表结构设计考虑未来业务扩展，预留适当的扩展字段