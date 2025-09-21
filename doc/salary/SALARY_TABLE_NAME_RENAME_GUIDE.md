# 薪酬模块表名规范化指南

## 修改背景

为了统一系统表名命名规范，将薪酬模块中所有以 `sys_salary_` 开头的表名修改为以 `salary_` 开头。这样可以使表名更加简洁，同时保持与系统其他业务模块表名命名风格的一致性。

## 修改内容

1. **实体类注释更新**：
   - 已更新 `SalaryItem.java` 实体类中的注释，将 `sys_salary_item` 改为 `salary_item`
   - 其他实体类（`SalaryStandard.java`、`SalaryStandardDetail.java`）已经使用正确的表名前缀

2. **Mapper文件确认**：
   - 所有Mapper XML文件（`SalaryItemMapper.xml`、`SalaryStandardMapper.xml`、`SalaryStandardDetailMapper.xml`）中已经使用了正确的表名前缀 `salary_`

3. **数据库表名重命名**：
   - 提供了 `rename_salary_tables.sql` 脚本，用于将数据库中所有以 `sys_salary_` 开头的表名重命名为 `salary_` 开头

## 执行步骤

1. **备份数据库**：
   - 在执行任何修改前，请确保对数据库进行完整备份，以防止意外情况发生

2. **执行重命名脚本**：
   - 使用MySQL数据库管理工具（如Navicat、SQLyog或phpMyAdmin）连接到ry-vue数据库
   - 执行 `rename_salary_tables.sql` 脚本
   - 脚本会尝试重命名所有可能存在的 `sys_salary_` 开头的表
   - 如遇"Table doesn't exist"错误，表示该表不存在或已经是新名称，可以忽略这些错误

3. **验证修改结果**：
   - 执行完成后，可以通过以下SQL语句检查修改是否成功：
     ```sql
     SHOW TABLES LIKE 'salary_%';
     ```
   - 确认所有预期的表都已重命名为 `salary_` 开头

4. **重启应用**：
   - 修改完成后，重启RuoYi-Vue应用程序以确保系统正确加载新的表名配置

## 注意事项

1. 此修改只会更改表名，不会影响表中的数据或结构
2. 如果在执行脚本后遇到任何问题，请立即恢复数据库备份
3. temp目录下的HTML文档可能仍引用 `sys_salary_` 前缀，这些只是文档，不会影响系统运行
4. 如果系统中还有其他地方使用了 `sys_salary_` 前缀的硬编码，请在执行脚本前进行修改

## 支持

如果在执行过程中遇到任何问题，请参考系统文档或联系技术支持。