// 完整数据验证脚本 - 检查前端、后端和数据库的一致性
const mysql = require('mysql2/promise');
const axios = require('axios');

// 数据库配置
const dbConfig = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// API配置
const API_CONFIG = {
  baseURL: 'http://localhost:8080',
  headers: {
    'Content-Type': 'application/json',
    // 如果需要认证，请取消下面的注释并填入有效的token
    // 'Authorization': 'Bearer YOUR_TOKEN_HERE'
  }
};

// 实例化axios
const apiClient = axios.create(API_CONFIG);

// 打印分隔线
function printSeparator(title) {
  console.log('\n' + '='.repeat(60));
  console.log(`  ${title}`);
  console.log('='.repeat(60));
}

// 检查数据库表结构和数据
async function checkDatabase() {
  printSeparator('1. 数据库表结构和数据检查');
  
  let connection;
  try {
    connection = await mysql.createConnection(dbConfig);
    console.log('✅ 成功连接到数据库');
    
    // 检查表结构
    const [columns] = await connection.execute(
      'SHOW FULL COLUMNS FROM saas_training_record'
    );
    
    console.log('\n📊 数据库表字段信息:');
    console.log('----------------------------------------');
    columns.forEach(column => {
      console.log(`${column.Field} (${column.Type}) - ${column.Comment || '无注释'}`);
    });
    
    // 检查数据
    const [rows] = await connection.execute('SELECT * FROM saas_training_record LIMIT 5');
    console.log(`\n📋 数据库中存在 ${rows.length} 条记录`);
    
    if (rows.length > 0) {
      console.log('\n📝 前2条记录示例:');
      console.log('----------------------------------------');
      rows.slice(0, 2).forEach((record, index) => {
        console.log(`记录 ${index + 1}:`);
        Object.entries(record).forEach(([key, value]) => {
          console.log(`  ${key}: ${value || 'NULL'}`);
        });
        console.log('----------------------------------------');
      });
    }
    
    return { columns, rows };
  } catch (error) {
    console.error('❌ 数据库检查失败:', error.message);
    return null;
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 检查API响应
async function checkApiResponse() {
  printSeparator('2. API响应检查');
  
  try {
    console.log(`🔍 正在调用API: ${API_CONFIG.baseURL}/saas/training/list`);
    const response = await apiClient.get('/saas/training/list', {
      params: {
        pageNum: 1,
        pageSize: 10
      }
    });
    
    console.log(`✅ API调用成功，状态码: ${response.status}`);
    
    if (!response.data || typeof response.data !== 'object') {
      console.error('❌ API返回的数据格式不正确');
      return null;
    }
    
    console.log('\n📊 API响应结构:');
    console.log('----------------------------------------');
    console.log(`- 状态: ${response.data.code === 200 ? '成功' : '失败'}`);
    console.log(`- 消息: ${response.data.msg || '无消息'}`);
    console.log(`- 总记录数: ${response.data.total || 0}`);
    console.log(`- 返回记录数: ${response.data.rows ? response.data.rows.length : 0}`);
    
    if (response.data.rows && response.data.rows.length > 0) {
      console.log('\n📝 API返回的前1条记录字段:');
      console.log('----------------------------------------');
      const firstRecord = response.data.rows[0];
      Object.keys(firstRecord).forEach(key => {
        console.log(`- ${key}: ${typeof firstRecord[key]}`);
      });
      
      console.log('\n📋 API返回的数据示例:');
      console.log('----------------------------------------');
      console.log(JSON.stringify(firstRecord, null, 2));
    }
    
    return response.data;
  } catch (error) {
    console.error('❌ API调用失败:', error.response?.status ? `状态码: ${error.response.status}, ${error.response.data?.msg || error.message}` : error.message);
    
    // 提供认证相关的帮助信息
    if (error.response?.status === 401) {
      console.log('\n💡 提示: API返回401未授权错误，可能需要添加有效的认证token。');
      console.log('        请在脚本中找到API_CONFIG.headers部分，添加有效的Authorization token。');
    }
    
    return null;
  }
}

// 分析不匹配问题
function analyzeMismatches(dbInfo, apiResponse) {
  printSeparator('3. 数据一致性分析');
  
  if (!dbInfo || !apiResponse || !apiResponse.rows || apiResponse.rows.length === 0) {
    console.log('⚠️ 无法进行完整的一致性分析，请确保数据库和API都能正常访问。');
    return;
  }
  
  const dbColumns = dbInfo.columns.map(col => col.Field);
  const apiFirstRecord = apiResponse.rows[0];
  const apiFields = Object.keys(apiFirstRecord);
  
  console.log('\n🔍 数据库与API返回字段对比:');
  console.log('----------------------------------------');
  
  // 检查API返回的字段在数据库中是否存在
  const extraApiFields = apiFields.filter(field => {
    // 转换驼峰命名为下划线命名进行比较
    const snakeCaseField = field.replace(/([A-Z])/g, '_$1').toLowerCase();
    return !dbColumns.includes(snakeCaseField);
  });
  
  if (extraApiFields.length > 0) {
    console.log('❌ API返回了数据库中不存在的字段:');
    extraApiFields.forEach(field => {
      console.log(`  - ${field}`);
    });
  } else {
    console.log('✅ API返回的所有字段在数据库中都有对应');
  }
  
  // 检查类型不匹配问题
  console.log('\n🔍 类型不匹配检查:');
  console.log('----------------------------------------');
  
  // tenantId类型检查
  const tenantIdType = typeof apiFirstRecord.tenantId;
  console.log(`- tenantId类型: ${tenantIdType}`);
  if (tenantIdType !== 'number') {
    console.log('  ⚠️ 警告: tenantId应该是数字类型，但API返回的是字符串类型');
    console.log('  这可能是由于后端实体类中tenantId定义为String类型导致的');
  }
  
  // 检查必填字段
  console.log('\n🔍 必填字段检查:');
  console.log('----------------------------------------');
  const requiredFields = ['id', 'tenantId', 'name', 'trainingTime', 'trainingContent'];
  requiredFields.forEach(field => {
    if (!(field in apiFirstRecord)) {
      console.log(`❌ 缺少必填字段: ${field}`);
    } else if (apiFirstRecord[field] === null || apiFirstRecord[field] === undefined || apiFirstRecord[field] === '') {
      console.log(`⚠️ 警告: 必填字段${field}的值为空`);
    } else {
      console.log(`✅ 字段${field}: 存在且有值`);
    }
  });
}

// 提供修复建议
function provideRecommendations() {
  printSeparator('4. 修复建议');
  
  console.log('\n💡 根据分析，以下是推荐的修复步骤:');
  console.log('----------------------------------------');
  console.log('1. 后端实体类修改:');
  console.log('   - 将SaasTrainingRecord.java中的tenantId类型从String改为Long');
  console.log('   - 移除数据库中不存在的字段: description, startTime, endTime, location, trainer, participants, status');
  console.log('   - 或者在数据库中添加这些缺失的字段');
  console.log('');
  console.log('2. 前端验证:');
  console.log('   - 确保API调用时添加了正确的认证token');
  console.log('   - 检查浏览器控制台是否有错误信息');
  console.log('   - 验证用户是否有saas:training:list权限');
  console.log('');
  console.log('3. 数据完整性:');
  console.log('   - 确保数据库中的记录包含了所有必填字段的值');
  console.log('   - 特别是tenantId字段需要正确设置');
  console.log('');
  console.log('4. 验证工具使用:');
  console.log('   - 使用本脚本检查API返回的数据格式');
  console.log('   - 在浏览器开发者工具中查看网络请求和响应');
}

// 主函数
async function main() {
  console.log('🚀 开始培训记录数据一致性验证...');
  
  // 1. 检查数据库
  const dbInfo = await checkDatabase();
  
  // 2. 检查API响应
  const apiResponse = await checkApiResponse();
  
  // 3. 分析不匹配问题
  analyzeMismatches(dbInfo, apiResponse);
  
  // 4. 提供修复建议
  provideRecommendations();
  
  console.log('\n✅ 验证完成！请根据分析结果进行必要的修复。');
}

// 运行主函数
main().catch(err => {
  console.error('❌ 验证过程中发生未捕获的错误:', err);
});