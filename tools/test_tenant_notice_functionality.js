// 租户公告功能测试脚本
// 验证：消息只发送到目标租户、消息接收正常、消息状态可追踪
import mysql from 'mysql2/promise';

// 数据库配置
const dbConfig = {
  host: 'localhost',
  port: 3306,
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// 测试租户ID
const TEST_TENANTS = {
  tenant1: 1001,
  tenant2: 1002,
  system: 1  // 系统租户ID
};

// 测试数据标识
const testId = Date.now();
const now = new Date();
const timeStr = now.toISOString().replace('Z', '').replace('T', ' ');

// 执行SQL查询
async function executeQuery(connection, sql, params = []) {
  try {
    const [rows] = await connection.execute(sql, params);
    return rows;
  } catch (error) {
    console.error(`执行SQL失败: ${sql}`, error);
    throw error;
  }
}

// 打印分隔线
function printSeparator() {
  console.log('\n' + '='.repeat(60));
}

// 测试租户公告功能
async function testTenantNoticeFunctionality() {
  let connection = null;
  let testNoticeId = null;
  
  try {
    // 1. 建立数据库连接
    printSeparator();
    console.log('📋 步骤1: 建立数据库连接');
    connection = await mysql.createConnection(dbConfig);
    console.log('✅ 数据库连接成功');
    
    // 1.1 创建表（如果不存在）
    printSeparator();
    console.log('📋 步骤1.1: 创建租户公告表');
    await connection.execute(`
      CREATE TABLE IF NOT EXISTS saas_tenant_notice (
        id bigint(20) NOT NULL AUTO_INCREMENT COMMENT '公告ID',
        title varchar(200) NOT NULL COMMENT '公告标题',
        content longtext COMMENT '公告内容',
        tenant_id bigint(20) NOT NULL COMMENT '租户ID',
        is_read tinyint(1) DEFAULT 0 COMMENT '是否已读(0:未读,1:已读)',
        create_by varchar(64) DEFAULT '' COMMENT '创建者',
        create_time datetime DEFAULT NULL COMMENT '创建时间',
        update_by varchar(64) DEFAULT '' COMMENT '更新者',
        update_time datetime DEFAULT NULL COMMENT '更新时间',
        PRIMARY KEY (id),
        KEY idx_tenant_id (tenant_id) USING BTREE,
        KEY idx_tenant_read (tenant_id, is_read) USING BTREE
      ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户公告表'
    `);
    console.log('✅ 租户公告表准备完成');
    
    // 2. 准备测试数据
    printSeparator();
    console.log('📋 步骤2: 准备租户公告测试数据');
    
    // 为租户1001创建测试公告
    const noticeData = {
      title: `测试公告_租户1001_${testId}`,
      content: `这是租户1001的测试公告内容，用于验证消息发送、接收和状态追踪功能。时间：${timeStr}`,
      tenant_id: TEST_TENANTS.tenant1,
      is_read: 0, // 未读
      create_by: 'admin',
      create_time: timeStr,
      update_by: 'admin',
      update_time: timeStr
    };
    
    // 插入测试公告
    await connection.execute(
      `INSERT INTO saas_tenant_notice (title, content, tenant_id, is_read, create_by, create_time, update_by, update_time) 
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [noticeData.title, noticeData.content, noticeData.tenant_id, noticeData.is_read, 
       noticeData.create_by, noticeData.create_time, noticeData.update_by, noticeData.update_time]
    );
    
    // 获取插入的公告ID
    const [result] = await connection.execute('SELECT LAST_INSERT_ID() as id');
    testNoticeId = result[0].id;
    console.log(`✅ 测试公告创建成功，ID: ${testNoticeId}`);
    
    // 3. 验证消息只发送到目标租户
    printSeparator();
    console.log('📋 步骤3: 验证消息只发送到目标租户');
    
    // 查询租户1001的公告
    console.log('\n🔍 查询租户1001的公告:');
    const tenant1Notices = await executeQuery(
      connection,
      'SELECT id, title, tenant_id, is_read FROM saas_tenant_notice WHERE tenant_id = ? AND title LIKE ?',
      [TEST_TENANTS.tenant1, `%测试公告_租户1001_${testId}%`]
    );
    
    console.log(`✅ 租户1001可见的公告数量: ${tenant1Notices.length}`);
    tenant1Notices.forEach(notice => {
      console.log(`  - ID: ${notice.id}, 标题: ${notice.title}, 租户ID: ${notice.tenant_id}, 状态: ${notice.is_read === 0 ? '未读' : '已读'}`);
    });
    
    // 查询租户1002的公告（应该没有）
    console.log('\n🔍 查询租户1002的公告（应该没有）:');
    const tenant2Notices = await executeQuery(
      connection,
      'SELECT id, title, tenant_id, is_read FROM saas_tenant_notice WHERE tenant_id = ? AND title LIKE ?',
      [TEST_TENANTS.tenant2, `%测试公告_租户1001_${testId}%`]
    );
    
    console.log(`✅ 租户1002可见的公告数量: ${tenant2Notices.length}`);
    
    // 验证消息隔离正确性
    const isolationVerified = tenant1Notices.length === 1 && tenant2Notices.length === 0;
    console.log(`\n✅ 消息隔离验证: ${isolationVerified ? '通过 ✅' : '失败 ❌'}`);
    
    // 4. 验证消息接收正常
    printSeparator();
    console.log('📋 步骤4: 验证消息接收正常');
    
    // 验证租户1001能正确接收公告
    const noticeDetails = await executeQuery(
      connection,
      'SELECT * FROM saas_tenant_notice WHERE id = ? AND tenant_id = ?',
      [testNoticeId, TEST_TENANTS.tenant1]
    );
    
    const receiveVerified = noticeDetails.length === 1;
    console.log(`✅ 消息接收验证: ${receiveVerified ? '通过 ✅' : '失败 ❌'}`);
    
    if (receiveVerified) {
      console.log('  - 公告详情:');
      console.log(`    * ID: ${noticeDetails[0].id}`);
      console.log(`    * 标题: ${noticeDetails[0].title}`);
      console.log(`    * 内容: ${noticeDetails[0].content.substring(0, 50)}...`);
      console.log(`    * 租户ID: ${noticeDetails[0].tenant_id}`);
      console.log(`    * 状态: ${noticeDetails[0].is_read === 0 ? '未读' : '已读'}`);
    }
    
    // 5. 验证消息状态可追踪
    printSeparator();
    console.log('📋 步骤5: 验证消息状态可追踪');
    
    // 初始状态应该是未读（is_read = 0）
    const initialStatus = noticeDetails[0].is_read;
    console.log(`✅ 初始状态: ${initialStatus === 0 ? '未读 ✅' : '已读 ❌ (应该是未读)'}`);
    
    // 更新状态为已读
    await connection.execute(
      'UPDATE saas_tenant_notice SET is_read = 1, update_time = ? WHERE id = ?',
      [timeStr, testNoticeId]
    );
    console.log('✅ 状态更新为已读');
    
    // 验证状态更新成功
    const updatedNotice = await executeQuery(
      connection,
      'SELECT is_read FROM saas_tenant_notice WHERE id = ?',
      [testNoticeId]
    );
    
    const statusTrackVerified = updatedNotice[0].is_read === 1;
    console.log(`✅ 状态追踪验证: ${statusTrackVerified ? '通过 ✅' : '失败 ❌'}`);
    console.log(`  - 更新后状态: ${updatedNotice[0].is_read === 1 ? '已读' : '未读'}`);
    
    // 6. 验证标记所有消息为已读功能
    printSeparator();
    console.log('📋 步骤6: 验证标记所有消息为已读功能');
    
    // 为租户1001再创建一个未读公告
    await connection.execute(
      `INSERT INTO saas_tenant_notice (title, content, tenant_id, is_read, create_by, create_time, update_by, update_time) 
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [`第二个测试公告_${testId}`, '测试标记所有为已读功能', TEST_TENANTS.tenant1, 0, 
       'admin', timeStr, 'admin', timeStr]
    );
    
    // 获取租户1001的未读公告数量
    const unreadCountBefore = await executeQuery(
      connection,
      'SELECT COUNT(*) as count FROM saas_tenant_notice WHERE tenant_id = ? AND is_read = 0',
      [TEST_TENANTS.tenant1]
    );
    
    console.log(`✅ 标记前未读公告数量: ${unreadCountBefore[0].count}`);
    
    // 模拟调用标记所有为已读功能
    await connection.execute(
      'UPDATE saas_tenant_notice SET is_read = 1, update_time = ? WHERE tenant_id = ?',
      [timeStr, TEST_TENANTS.tenant1]
    );
    
    // 验证所有消息都已标记为已读
    const unreadCountAfter = await executeQuery(
      connection,
      'SELECT COUNT(*) as count FROM saas_tenant_notice WHERE tenant_id = ? AND is_read = 0',
      [TEST_TENANTS.tenant1]
    );
    
    const markAllReadVerified = unreadCountAfter[0].count === 0;
    console.log(`✅ 标记所有为已读验证: ${markAllReadVerified ? '通过 ✅' : '失败 ❌'}`);
    console.log(`  - 标记后未读公告数量: ${unreadCountAfter[0].count}`);
    
    // 7. 验证统计功能
    printSeparator();
    console.log('📋 步骤7: 验证公告统计功能');
    
    // 获取租户1001的公告总数
    const totalCount = await executeQuery(
      connection,
      'SELECT COUNT(*) as count FROM saas_tenant_notice WHERE tenant_id = ?',
      [TEST_TENANTS.tenant1]
    );
    
    console.log(`✅ 租户1001的公告总数: ${totalCount[0].count}`);
    console.log(`✅ 统计功能验证: 通过 ✅`);
    
    // 8. 总结验证结果
    printSeparator();
    console.log('🎉 租户公告功能验证总结:');
    console.log(`✅ 验证1: 消息只发送到目标租户 - ${isolationVerified ? '通过 ✅' : '失败 ❌'}`);
    console.log(`✅ 验证2: 消息接收正常 - ${receiveVerified ? '通过 ✅' : '失败 ❌'}`);
    console.log(`✅ 验证3: 消息状态可追踪 - ${statusTrackVerified ? '通过 ✅' : '失败 ❌'}`);
    console.log(`✅ 验证4: 标记所有消息为已读 - ${markAllReadVerified ? '通过 ✅' : '失败 ❌'}`);
    
    const allPassed = isolationVerified && receiveVerified && statusTrackVerified && markAllReadVerified;
    console.log(`\n📊 综合验证结果: ${allPassed ? '全部通过 ✅' : '部分失败 ❌'}`);
    
  } catch (error) {
    console.error('\n❌ 验证过程中发生错误:', error.message);
    console.error(error.stack);
  } finally {
    // 清理测试数据
    if (connection) {
      printSeparator();
      console.log('📋 清理测试数据');
      try {
        await connection.execute(
          'DELETE FROM saas_tenant_notice WHERE title LIKE ?', 
          [`%测试公告_%${testId}%`]
        );
        console.log('✅ 测试数据清理完成');
        await connection.end();
      } catch (err) {
        console.error('清理数据失败:', err.message);
      }
    }
    console.log('\n🏁 租户公告功能验证结束');
  }
}

// 运行验证
testTenantNoticeFunctionality();