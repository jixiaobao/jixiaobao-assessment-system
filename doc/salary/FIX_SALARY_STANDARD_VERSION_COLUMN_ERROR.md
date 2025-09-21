# 薪酬标准表版本号字段错误修复指南

## 错误描述

系统运行时出现以下数据库查询错误：

```
### Error querying database. Cause: java.sql.SQLSyntaxErrorException: Unknown column 'version' in 'field list'
### The error may exist in file [E:\BaiduSyncdisk\设计竞品\RuoYi-Vue-master\salary-system\target\classes\mapper\SalaryStandardMapper.xml]
### The error may involve com.ruoyi.salary.mapper.SalaryStandardMapper.selectSalaryStandardList-Inline
### The error occurred while setting parameters
### SQL: select standard_id, standard_name, post_id, post_name, version, effective_date, expiry_date, status, remark, create_by, create_time, update_by, update_time from salary_standard LIMIT ?
### Cause: java.sql.SQLSyntaxErrorException: Unknown column 'version' in 'field list' ; bad SQL grammar []; nested exception is java.sql.SQLSyntaxErrorException: Unknown column 'version' in 'field list'
```

## 问题分析

这个错误的根本原因是：

1. 在最近的代码修改中，我们在`SalaryStandardMapper.xml`文件中添加了对`version`字段的引用（用于支持版本号的保存和回显功能）
2. 但是，数据库中的`salary_standard`表实际上并没有这个`version`字段
3. 当系统尝试执行包含`version`字段的SQL查询时，数据库抛出了"Unknown column 'version' in 'field list'"错误

## 解决方法

我们需要在数据库的`salary_standard`表中添加缺失的`version`字段。为此，我们提供了一个SQL脚本`add_version_column_to_salary_standard.sql`，用于添加这个字段。

## 执行步骤

请按照以下步骤执行修复操作：

1. **备份数据库**：
   - 在执行任何修改前，请确保对数据库进行完整备份，以防止意外情况发生

2. **连接数据库**：
   - 使用MySQL数据库管理工具（如Navicat、SQLyog、phpMyAdmin或MySQL命令行）连接到ry-vue数据库
   - 确保使用的数据库账户具有足够的权限来修改表结构

3. **执行SQL脚本**：
   - 打开`add_version_column_to_salary_standard.sql`文件
   - 将脚本内容复制到数据库管理工具的查询编辑器中
   - 执行该SQL脚本

4. **验证执行结果**：
   - 检查执行结果，确保没有错误发生
   - 如果执行成功，系统会提示"Query OK, 0 rows affected"或类似信息
   - 如果执行时提示"Duplicate column name 'version'"，说明字段已存在，可以忽略这个错误

5. **重启应用程序**：
   - 执行完SQL脚本后，重启RuoYi-Vue应用程序
   - 这确保应用程序能够正确识别数据库中的新字段

## 验证方法

要验证问题是否已解决，请按照以下步骤操作：

1. 重新启动应用程序
2. 访问薪酬标准管理页面
3. 尝试查询、新增或修改薪酬标准
4. 确认操作是否能够成功完成，没有出现之前的数据库错误

## 注意事项

1. 此修复仅涉及数据库结构的修改，不会影响已有的数据
2. 如果在执行脚本时遇到权限问题，请联系数据库管理员获取帮助
3. 如果修复后仍然存在问题，请查看应用程序日志获取更详细的错误信息
4. 此修复是之前对`SalaryStandardMapper.xml`文件修改的配套操作，两者配合使用才能完整解决版本号字段的保存和回显问题

## 故障排除

如果执行脚本后仍然遇到问题：

1. **确认字段是否成功添加**：
   - 执行以下SQL查询来检查字段是否存在：
     ```sql
     DESCRIBE salary_standard;
     ```
   - 确认结果列表中是否包含`version`字段

2. **检查表名是否正确**：
   - 确认数据库中是否存在名为`salary_standard`的表（注意大小写）
   - 某些数据库配置可能区分大小写

3. **检查SQL语法**：
   - 确认使用的SQL语法与数据库版本兼容
   - 对于某些旧版本的MySQL，可能需要调整SQL语法

如果问题仍然存在，请联系系统管理员或技术支持人员获取进一步帮助。