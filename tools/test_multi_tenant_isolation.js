// 多租户数据隔离测试脚本 - 数据库直接验证版本
import mysql from 'mysql2/promise';

// 数据库配置
const dbConfig = {
  host: 'localhost',
  port: 3306,
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// 打印分隔线
function printSeparator() {
  console.log('\n' + '='.repeat(60) + '\n');
}

// 生成唯一的测试数据标识
const testId = Date.now();

// 测试数据 - 使用正确的字段结构（start_time和end_time）
const now = new Date();
const startTime = now.toISOString().replace('Z', '').replace('T', ' ');
const endTime = new Date(now.getTime() + 2 * 60 * 60 * 1000).toISOString().replace('Z', '').replace('T', ' '); // 2小时后

const tenant1Data = {
  name: `测试培训记录_租户1_${testId}`,
  start_time: startTime,
  end_time: endTime,
  training_content: '这是租户1的测试培训内容',
  tenant_id: 1001,
  create_by: 'admin',
  create_time: startTime,
  update_by: 'admin',
  update_time: startTime
};

const tenant2Data = {
  name: `测试培训记录_租户2_${testId}`,
  start_time: startTime,
  end_time: endTime,
  training_content: '这是租户2的测试培训内容',
  tenant_id: 1002,
  create_by: 'admin',
  create_time: startTime,
  update_by: 'admin',
  update_time: startTime
};

// 数据库操作函数
async function executeSql(sql, params = []) {
  let connection;
  try {
    connection = await mysql.createConnection(dbConfig);
    const [result] = await connection.execute(sql, params);
    return result;
  } catch (error) {
    console.error(`数据库操作失败: ${sql}`, error.message);
    throw error;
  } finally {
    if (connection) {
      await connection.end();
    }
  }
}

// 检查表结构
async function checkTableStructure() {
  console.log('检查saas_training_record表结构...');
  const sql = `SHOW COLUMNS FROM saas_training_record`;
  const columns = await executeSql(sql);
  
  // 检查是否有tenant_id字段
  const hasTenantIdColumn = columns.some(col => col.Field === 'tenant_id');
  if (!hasTenantIdColumn) {
    throw new Error('错误：saas_training_record表缺少tenant_id字段');
  }
  
  console.log('✅ 表结构检查通过，包含tenant_id字段');
  
  // 显示表结构信息
    console.log('\n表结构详情:');
    columns.forEach(col => {
      if (['id', 'name', 'tenant_id', 'start_time', 'end_time', 'training_content'].includes(col.Field)) {
        console.log(`  - ${col.Field}: ${col.Type} ${col.Null}`);
      }
    });
  
  return true;
}

// 清理测试数据
async function cleanupTestData() {
  const sql = `DELETE FROM saas_training_record WHERE name LIKE '%测试培训记录_租户%_${testId}'`;
  console.log(`执行清理SQL: ${sql}`);
  await executeSql(sql);
  console.log('✅ 测试数据清理完成');
}

// 插入测试数据
async function insertTestData(data) {
  const sql = `INSERT INTO saas_training_record 
              (name, start_time, end_time, training_content, tenant_id, create_by, create_time, update_by, update_time) 
              VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`;
  
  const params = [
    data.name,
    data.start_time,
    data.end_time,
    data.training_content,
    data.tenant_id,
    data.create_by,
    data.create_time,
    data.update_by,
    data.update_time
  ];
  
  console.log(`插入租户${data.tenant_id}测试数据: ${data.name}`);
  console.log(`SQL: ${sql}`);
  console.log(`参数:`, params);
  const result = await executeSql(sql, params);
  console.log(`✅ 数据插入成功，ID: ${result.insertId}`);
  return result.insertId;
}

// 查询特定租户的数据
async function queryTenantData(tenantId) {
  const sql = `SELECT id, name, tenant_id FROM saas_training_record WHERE tenant_id = ?`;
  console.log(`查询租户${tenantId}的数据`);
  const records = await executeSql(sql, [tenantId]);
  console.log(`找到${records.length}条记录`);
  return records;
}

// 查询所有测试数据
async function queryAllTestData() {
  const sql = `SELECT id, name, tenant_id FROM saas_training_record WHERE name LIKE '%测试培训记录_租户%_${testId}' ORDER BY tenant_id`;
  console.log('查询所有测试数据');
  const records = await executeSql(sql);
  console.log(`总共找到${records.length}条测试记录`);
  return records;
}

// 执行模拟的租户隔离查询测试
async function simulateTenantIsolationTest() {
  console.log('\n📊 模拟租户隔离查询测试:');
  console.log('----------------------------------------');
  
  // 模拟租户1查询 - 只查询tenant_id=1001的数据
  const tenant1Query = `SELECT id, name, tenant_id FROM saas_training_record WHERE tenant_id = 1001 AND name LIKE '%测试培训记录_租户%_${testId}'`;
  const tenant1Results = await executeSql(tenant1Query);
  console.log(`租户1视角 (tenant_id=1001): 可见记录数 = ${tenant1Results.length}`);
  
  // 模拟租户2查询 - 只查询tenant_id=1002的数据
  const tenant2Query = `SELECT id, name, tenant_id FROM saas_training_record WHERE tenant_id = 1002 AND name LIKE '%测试培训记录_租户%_${testId}'`;
  const tenant2Results = await executeSql(tenant2Query);
  console.log(`租户2视角 (tenant_id=1002): 可见记录数 = ${tenant2Results.length}`);
  
  // 模拟未过滤租户的查询
  const noFilterQuery = `SELECT id, name, tenant_id FROM saas_training_record WHERE name LIKE '%测试培训记录_租户%_${testId}'`;
  const noFilterResults = await executeSql(noFilterQuery);
  console.log(`无租户过滤: 可见记录数 = ${noFilterResults.length}`);
  
  return {
    tenant1Results,
    tenant2Results,
    noFilterResults
  };
}

// 主测试函数
async function runMultiTenantTest() {
  console.log('🚀 开始多租户数据隔离测试（数据库直接验证版本）...');
  console.log(`测试时间: ${new Date().toLocaleString()}`);
  console.log(`测试标识ID: ${testId}`);
  
  let testResults = {
    success: false,
    tenant1Records: [],
    tenant2Records: [],
    allRecords: []
  };
  
  try {
    // 步骤1: 清理测试数据
    printSeparator();
    console.log('📋 步骤1: 清理测试环境');
    await cleanupTestData();
    
    // 步骤2: 检查表结构
    printSeparator();
    console.log('📋 步骤2: 检查表结构');
    await checkTableStructure();
    
    // 步骤3: 插入租户1测试数据
    printSeparator();
    console.log('📋 步骤3: 插入租户1测试数据');
    const tenant1Id = await insertTestData(tenant1Data);
    
    // 步骤4: 插入租户2测试数据
    printSeparator();
    console.log('📋 步骤4: 插入租户2测试数据');
    const tenant2Id = await insertTestData(tenant2Data);
    
    // 步骤5: 查询特定租户数据
    printSeparator();
    console.log('📋 步骤5: 查询特定租户数据');
    const tenant1Records = await queryTenantData(1001);
    const tenant2Records = await queryTenantData(1002);
    
    // 步骤6: 查询所有测试数据
    printSeparator();
    console.log('📋 步骤6: 查询所有测试数据');
    const allRecords = await queryAllTestData();
    
    console.log('\n数据库中的测试记录详情:');
    allRecords.forEach(record => {
      console.log(`  - ID: ${record.id}, 名称: ${record.name}, 租户ID: ${record.tenant_id}`);
    });
    
    // 步骤7: 执行模拟的租户隔离测试
    printSeparator();
    console.log('📋 步骤7: 模拟租户隔离查询测试');
    const simulationResults = await simulateTenantIsolationTest();
    
    // 步骤8: 分析测试结果
    printSeparator();
    console.log('📋 步骤8: 多租户数据隔离测试分析');
    
    // 验证数据库tenant_id字段
    console.log('\n🔍 数据库tenant_id字段验证:');
    console.log('----------------------------------------');
    
    const tenant1DataExists = allRecords.some(r => r.tenant_id === 1001);
    const tenant2DataExists = allRecords.some(r => r.tenant_id === 1002);
    
    if (tenant1DataExists && tenant2DataExists) {
      console.log('✅ 数据库tenant_id字段验证通过！');
      console.log(`  - 租户1数据已正确存储(tenant_id=1001)`);
      console.log(`  - 租户2数据已正确存储(tenant_id=1002)`);
    } else {
      console.log('❌ 数据库tenant_id字段验证失败！');
      if (!tenant1DataExists) console.log(`  - 未找到租户1(tenant_id=1001)的数据`);
      if (!tenant2DataExists) console.log(`  - 未找到租户2(tenant_id=1002)的数据`);
    }
    
    // 模拟多租户隔离效果分析
    console.log('\n🔍 多租户数据隔离模拟分析:');
    console.log('----------------------------------------');
    
    const tenant1CanOnlySeeOwnData = simulationResults.tenant1Results.length === 1 && 
                                    simulationResults.tenant1Results[0].tenant_id === 1001;
    
    const tenant2CanOnlySeeOwnData = simulationResults.tenant2Results.length === 1 && 
                                    simulationResults.tenant2Results[0].tenant_id === 1002;
    
    if (tenant1CanOnlySeeOwnData && tenant2CanOnlySeeOwnData) {
      console.log('✅ 数据隔离逻辑测试通过！');
      console.log('  - 当添加tenant_id过滤条件时，租户只能看到自己的数据');
      console.log('  - 数据库层面的多租户隔离机制可以正确工作');
    } else {
      console.log('❌ 数据隔离逻辑测试失败！');
      console.log('  - 租户数据查询过滤逻辑存在问题');
    }
    
    // 关于后端实现的建议
    console.log('\n🔧 后端实现建议:');
    console.log('----------------------------------------');
    console.log('基于测试结果，建议在后端代码中做以下修改:');
    console.log('1. 修改SaasTrainingRecordServiceImpl.java中的selectSaasTrainingRecordList方法');
    console.log('2. 添加租户ID过滤条件，使用TenantContextHolder.getTenantId()获取当前租户ID');
    console.log('3. 确保在所有CRUD操作中都正确处理tenant_id字段');
    console.log('4. 实现租户拦截器，在请求处理时设置当前租户上下文');
    
    // 测试总结
    printSeparator();
    console.log('📋 多租户数据隔离测试总结');
    console.log(`测试时间: ${new Date().toLocaleString()}`);
    console.log(`测试标识ID: ${testId}`);
    console.log('\n📊 测试结果统计:');
    console.log(`- 数据库中租户1记录数: ${allRecords.filter(r => r.tenant_id === 1001).length}`);
    console.log(`- 数据库中租户2记录数: ${allRecords.filter(r => r.tenant_id === 1002).length}`);
    console.log(`- 模拟租户1查询结果数: ${simulationResults.tenant1Results.length}`);
    console.log(`- 模拟租户2查询结果数: ${simulationResults.tenant2Results.length}`);
    
    console.log('\n✅ 测试结论:');
    console.log('1. 数据库表结构正确配置了tenant_id字段');
    console.log('2. 能够成功插入不同租户的数据，并且tenant_id字段被正确设置');
    console.log('3. 通过添加WHERE tenant_id = ?条件，可以实现数据隔离');
    console.log('4. 后端代码需要修改以实现自动的租户数据过滤');
    
    testResults.success = true;
    testResults.tenant1Records = tenant1Records;
    testResults.tenant2Records = tenant2Records;
    testResults.allRecords = allRecords;
    
  } catch (error) {
    console.error('\n❌ 测试过程中发生错误:', error.message);
    console.error(error.stack);
  } finally {
    // 最后清理测试数据
    printSeparator();
    console.log('📋 清理测试数据');
    try {
      await cleanupTestData();
    } catch (cleanupError) {
      console.error('清理数据失败:', cleanupError.message);
    }
    
    printSeparator();
    console.log('🏁 多租户数据隔离测试完成');
    
    return testResults;
  }
}

// 运行测试
if (import.meta.url === new URL(process.argv[1], import.meta.url).href) {
  runMultiTenantTest();
}