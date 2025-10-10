// 最终验证脚本 - 检查培训记录模块的完整性和一致性
const fs = require('fs');
const path = require('path');

// 打印分隔线
function printSeparator(title) {
  console.log('\n' + '='.repeat(70));
  console.log(`  ${title}`);
  console.log('='.repeat(70));
}

// 打印检查结果
function printCheckResult(checkName, isPassed, details = '') {
  console.log(`${isPassed ? '✅' : '❌'} ${checkName}: ${isPassed ? '通过' : '未通过'}`);
  if (details) {
    console.log(`    ${details}`);
  }
}

// 读取文件内容
function readFileContent(filePath) {
  try {
    return fs.readFileSync(filePath, 'utf8');
  } catch (error) {
    console.error(`读取文件失败: ${filePath}`, error.message);
    return null;
  }
}

// 检查数据库表结构与后端实体类匹配性
function checkDbToEntityMatch() {
  printSeparator('1. 数据库表结构与后端实体类匹配检查');
  
  const dbTableSql = readFileContent(path.join(__dirname, '../sql/saas/saas_training_record.sql'));
  const entityClass = readFileContent(path.join(__dirname, '../ruoyi-system/src/main/java/com/ruoyi/system/domain/SaasTrainingRecord.java'));
  
  if (!dbTableSql || !entityClass) {
    printCheckResult('文件读取', false, '无法读取数据库表定义或实体类文件');
    return;
  }
  
  // 从数据库表定义中提取字段名
  const dbFields = [];
  const fieldRegex = /`(\w+)`\s+\w+.*COMMENT\s+'([^']+)'/g;
  let match;
  while ((match = fieldRegex.exec(dbTableSql)) !== null) {
    dbFields.push({ name: match[1], comment: match[2] });
  }
  
  // 从实体类中提取字段名
  const entityFields = [];
  const entityFieldRegex = /private\s+(\w+)\s+(\w+);/g;
  while ((match = entityFieldRegex.exec(entityClass)) !== null) {
    entityFields.push({ name: match[2], type: match[1] });
  }
  
  console.log('\n数据库表字段:');
  dbFields.forEach(field => console.log(`  - ${field.name}: ${field.comment}`));
  
  console.log('\n实体类字段:');
  entityFields.forEach(field => console.log(`  - ${field.name}: ${field.type}`));
  
  // 检查匹配情况
  const dbFieldNames = dbFields.map(f => f.name);
  const entityFieldNames = entityFields.map(f => f.name);
  
  // 数据库字段转换为驼峰命名进行比较
  function toCamelCase(str) {
    return str.replace(/_([a-z])/g, (g) => g[1].toUpperCase());
  }
  
  const camelCaseDbFields = dbFieldNames.map(toCamelCase);
  
  // 检查实体类是否包含所有数据库字段（除了基础字段）
  const coreDbFields = ['tenant_id', 'name', 'training_time', 'training_content', 'remark'];
  const coreCamelDbFields = coreDbFields.map(toCamelCase);
  
  let allCoreFieldsPresent = true;
  const missingFields = [];
  
  coreCamelDbFields.forEach(field => {
    if (!entityFieldNames.includes(field)) {
      allCoreFieldsPresent = false;
      missingFields.push(field);
    }
  });
  
  printCheckResult('核心字段匹配', allCoreFieldsPresent, missingFields.length > 0 ? `缺失字段: ${missingFields.join(', ')}` : '所有核心字段均匹配');
  
  // 检查tenantId类型
  const tenantIdType = entityFields.find(f => f.name === 'tenantId')?.type;
  printCheckResult('tenantId类型', tenantIdType === 'Long', `期望: Long, 实际: ${tenantIdType || '未找到'}`);
  
  // 检查是否移除了数据库中不存在的字段
  const removedFields = ['description', 'startTime', 'endTime', 'location', 'trainer', 'participants', 'status'];
  let allRemovedFieldsAbsent = true;
  const remainingFields = [];
  
  removedFields.forEach(field => {
    if (entityFieldNames.includes(field)) {
      allRemovedFieldsAbsent = false;
      remainingFields.push(field);
    }
  });
  
  printCheckResult('移除多余字段', allRemovedFieldsAbsent, remainingFields.length > 0 ? `仍存在多余字段: ${remainingFields.join(', ')}` : '已成功移除所有多余字段');
}

// 检查后端实体类与前端显示字段匹配性
function checkEntityToFrontendMatch() {
  printSeparator('2. 后端实体类与前端显示字段匹配检查');
  
  const entityClass = readFileContent(path.join(__dirname, '../ruoyi-system/src/main/java/com/ruoyi/system/domain/SaasTrainingRecord.java'));
  const frontendVue = readFileContent(path.join(__dirname, '../ruoyi-ui/src/views/saas/training/index.vue'));
  
  if (!entityClass || !frontendVue) {
    printCheckResult('文件读取', false, '无法读取实体类或前端Vue文件');
    return;
  }
  
  // 从实体类中提取字段名
  const entityFields = [];
  const entityFieldRegex = /private\s+(\w+)\s+(\w+);/g;
  let match;
  while ((match = entityFieldRegex.exec(entityClass)) !== null) {
    entityFields.push({ name: match[2], type: match[1] });
  }
  
  // 从前端Vue中提取表格显示字段
  const tableFields = [];
  const tableFieldRegex = /<el-table-column[^>]+prop="([^"]+)"/g;
  while ((match = tableFieldRegex.exec(frontendVue)) !== null) {
    tableFields.push(match[1]);
  }
  
  // 从前端Vue中提取表单字段
  const formFields = [];
  const formFieldRegex = /v-model="form\.(\w+)"/g;
  while ((match = formFieldRegex.exec(frontendVue)) !== null) {
    formFields.push(match[1]);
  }
  
  const entityFieldNames = entityFields.map(f => f.name);
  
  console.log('\n前端表格显示字段:', tableFields.join(', '));
  console.log('前端表单字段:', formFields.join(', '));
  
  // 检查表格字段是否都在实体类中存在
  let allTableFieldsPresent = true;
  const missingTableFields = [];
  
  tableFields.forEach(field => {
    if (!entityFieldNames.includes(field) && !['createBy', 'createTime'].includes(field)) {
      allTableFieldsPresent = false;
      missingTableFields.push(field);
    }
  });
  
  printCheckResult('表格字段匹配', allTableFieldsPresent, missingTableFields.length > 0 ? `表格中存在实体类没有的字段: ${missingTableFields.join(', ')}` : '所有表格字段均匹配');
  
  // 检查表单字段是否都在实体类中存在
  let allFormFieldsPresent = true;
  const missingFormFields = [];
  
  formFields.forEach(field => {
    if (!entityFieldNames.includes(field)) {
      allFormFieldsPresent = false;
      missingFormFields.push(field);
    }
  });
  
  printCheckResult('表单字段匹配', allFormFieldsPresent, missingFormFields.length > 0 ? `表单中存在实体类没有的字段: ${missingFormFields.join(', ')}` : '所有表单字段均匹配');
}

// 检查API调用中的数据类型处理
function checkApiTypeHandling() {
  printSeparator('3. API调用中的数据类型处理检查');
  
  const apiFile = readFileContent(path.join(__dirname, '../ruoyi-ui/src/api/saas/training.js'));
  
  if (!apiFile) {
    printCheckResult('文件读取', false, '无法读取API调用文件');
    return;
  }
  
  // 检查tenantId类型转换
  const tenantIdNumberRegex = /tenantId:\s+data\.tenantId\s+\?\s+Number\(data\.tenantId\)/;
  const hasNumberConversion = tenantIdNumberRegex.test(apiFile);
  
  printCheckResult('tenantId类型转换', hasNumberConversion, hasNumberConversion ? '正确使用Number()转换为数字类型' : '未正确转换tenantId类型');
  
  // 检查是否移除了不必要的remark字段处理
  const remarkRemovalRegex = /delete\s+\w+\.remark/;
  const hasRemarkRemoval = remarkRemovalRegex.test(apiFile);
  
  printCheckResult('移除多余的remark字段处理', !hasRemarkRemoval, hasRemarkRemoval ? '仍存在不必要的remark字段移除逻辑' : '已移除不必要的remark字段处理');
}

// 提供修复总结
function provideFixSummary() {
  printSeparator('4. 修复总结与后续步骤');
  
  console.log('\n已完成的修复:');
  console.log('----------------------------------------');
  console.log('1. 后端实体类修改:');
  console.log('   - 将tenantId类型从String改为Long，与数据库bigint类型匹配');
  console.log('   - 移除了数据库中不存在的字段：description、startTime、endTime、location、trainer、participants、status');
  console.log('   - 添加了数据库中存在但实体类中缺失的remark字段');
  console.log('');
  console.log('2. 前端API调用修改:');
  console.log('   - 将tenantId的类型转换从String()改为Number()，确保前端传递数字类型');
  console.log('   - 移除了不必要的remark字段移除逻辑');
  console.log('');
  console.log('3. 前端页面优化:');
  console.log('   - 移除了表格中不存在的字段显示');
  console.log('   - 调整了表单验证规则');
  
  console.log('\n后续验证步骤:');
  console.log('----------------------------------------');
  console.log('1. 重启后端服务，确保实体类修改生效');
  console.log('2. 清除浏览器缓存，重新登录系统');
  console.log('3. 访问培训记录页面，检查列表是否正常显示');
  console.log('4. 尝试新增、修改、删除操作，验证数据一致性');
  console.log('5. 使用浏览器开发者工具检查API请求和响应数据格式');
  
  console.log('\n可能需要的额外修复:');
  console.log('----------------------------------------');
  console.log('1. 如果API调用仍然返回401认证失败，请检查登录状态和token有效性');
  console.log('2. 确保用户拥有saas:training:list权限');
  console.log('3. 检查数据库中的记录是否包含有效的tenantId值');
}

// 主函数
function main() {
  console.log('🚀 培训记录模块一致性验证开始...');
  
  // 执行各项检查
  checkDbToEntityMatch();
  checkEntityToFrontendMatch();
  checkApiTypeHandling();
  
  // 提供修复总结
  provideFixSummary();
  
  console.log('\n✅ 验证完成！请根据报告进行必要的验证和测试。');
}

// 运行验证
main();