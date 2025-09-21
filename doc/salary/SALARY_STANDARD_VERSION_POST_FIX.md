# 薪酬标准版本号和关联岗位字段修复说明

## 问题描述

在薪酬标准管理功能中，存在以下问题：
1. 版本号字段无法保存到数据库，也不能在修改页面回显
2. 关联岗位字段（postId和postName）也存在保存失败和不能正确回显的问题

## 问题原因分析

通过检查代码，发现了以下问题：

1. **版本号（version）字段缺失**：
   - 在`SalaryStandardMapper.xml`文件中，完全缺少了对`version`字段的处理
   - 结果映射（resultMap）中没有version字段的映射
   - 查询列（selectSalaryStandardVo）中没有包含version字段
   - 插入语句（insertSalaryStandard）中没有处理version字段
   - 更新语句（updateSalaryStandard）中没有处理version字段

2. **关联岗位字段查询缺失**：
   - 在`selectSalaryStandardVo` SQL片段中，没有包含`post_id`和`post_name`字段的查询
   - 这导致在查询薪酬标准详情时，无法正确获取关联岗位信息

## 解决方法

已对`SalaryStandardMapper.xml`文件进行了以下修改：

### 1. 添加版本号字段的处理

- **结果映射**：在`resultMap`中添加了version字段的映射配置
  ```xml
  <result property="version" column="version" />
  ```

- **查询列定义**：在`selectSalaryStandardVo` SQL片段中添加了version字段
  ```xml
  select standard_id, standard_name, post_id, post_name, version, effective_date, expiry_date, status, remark, create_by, create_time, update_by, update_time 
  from salary_standard
  ```

- **插入语句**：在`insertSalaryStandard`语句中添加了version字段的处理
  ```xml
  <if test="version != null and version != ''">version,</if>
  ```
  ```xml
  <if test="version != null and version != ''">#{version},</if>
  ```

- **更新语句**：在`updateSalaryStandard`语句中添加了version字段的处理
  ```xml
  <if test="version != null and version != ''">version = #{version},</if>
  ```

### 2. 添加关联岗位字段的查询

- 在`selectSalaryStandardVo` SQL片段中添加了`post_id`和`post_name`字段，确保查询结果包含关联岗位信息

## 使用说明

修复完成后，用户可以按照以下步骤验证功能是否正常：

1. **新增薪酬标准**：
   - 填写标准名称、版本号、选择关联岗位等信息
   - 添加薪酬明细
   - 点击"确定"保存
   - 检查新创建的薪酬标准是否正确显示版本号和关联岗位信息

2. **修改薪酬标准**：
   - 选择一条已存在的薪酬标准，点击"修改"
   - 检查版本号和关联岗位信息是否正确回显
   - 修改这些字段的值，点击"确定"保存
   - 确认修改是否成功，字段值是否正确更新

## 注意事项

1. 此修复仅针对后端SQL映射文件进行了修改，前端代码本身没有问题
2. 如果修复后仍然存在问题，请检查数据库表结构是否包含version字段
3. 确保在测试前重新编译和部署应用程序，以确保修改生效
4. 如果遇到其他问题，请查看应用程序日志获取更详细的错误信息

## 故障排除

如果在验证过程中遇到以下问题，请尝试相应的解决方法：

1. **版本号仍然不显示**：
   - 确认数据库中`salary_standard`表是否存在`version`字段
   - 检查数据库中的记录是否真的保存了版本号值
   - 查看浏览器控制台是否有错误信息

2. **关联岗位信息仍然不显示**：
   - 确认数据库中`salary_standard`表是否存在`post_id`和`post_name`字段
   - 检查岗位管理模块是否正常工作，确保岗位数据存在
   - 查看网络请求和响应，确认后端是否正确返回了岗位信息

如果问题仍然存在，请联系系统管理员或技术支持人员。