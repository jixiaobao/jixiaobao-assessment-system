const mysql = require('mysql2/promise');

// 数据库配置
const config = {
  host: 'localhost',
  port: 3306,
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue',
  connectTimeout: 10000
};

// 测试数据
const testData = [
  {
    tenant_id: '1',
    name: '新员工入职培训',
    description: '公司文化、规章制度和工作流程培训',
    start_time: '2023-05-10 09:00:00',
    end_time: '2023-05-10 17:00:00',
    location: '总部会议室A',
    trainer: '张经理',
    participants: '张三,李四,王五',
    status: 1,
    training_time: '2023-05-10 09:00:00',
    training_content: '公司简介、企业文化、管理制度、安全培训、IT系统使用',
    create_by: 'admin',
    update_by: 'admin'
  },
  {
    tenant_id: '1',
    name: '产品更新培训',
    description: '最新产品功能和销售技巧培训',
    start_time: '2023-05-15 10:00:00',
    end_time: '2023-05-15 12:00:00',
    location: '线上会议',
    trainer: '产品经理',
    participants: '销售团队全体成员',
    status: 1,
    training_time: '2023-05-15 10:00:00',
    training_content: '新产品功能介绍、市场定位、销售策略、常见问题解答',
    create_by: 'admin',
    update_by: 'admin'
  },
  {
    tenant_id: '1',
    name: '技能提升培训',
    description: '专业技能提升和职业发展培训',
    start_time: '2023-05-20 14:00:00',
    end_time: '2023-05-20 16:30:00',
    location: '培训中心',
    trainer: '外部专家',
    participants: '技术部员工',
    status: 0,
    training_time: '2023-05-20 14:00:00',
    training_content: '最新技术趋势、项目管理方法、团队协作技巧',
    create_by: 'admin',
    update_by: 'admin'
  }
];

async function addTestData() {
  let connection = null;
  
  try {
    // 建立数据库连接
    connection = await mysql.createConnection(config);
    console.log('✓ 数据库连接成功');
    
    // 插入测试数据
    for (const data of testData) {
      const sql = `
        INSERT INTO saas_training_record (
          tenant_id, name, description, start_time, end_time, location,
          trainer, participants, status, training_time, training_content,
          create_by, update_by, create_time, update_time
        ) VALUES (
          ?, ?, ?, ?, ?, ?,
          ?, ?, ?, ?, ?,
          ?, ?, NOW(), NOW()
        )
      `;
      
      const [result] = await connection.execute(sql, [
        data.tenant_id,
        data.name,
        data.description,
        data.start_time,
        data.end_time,
        data.location,
        data.trainer,
        data.participants,
        data.status,
        data.training_time,
        data.training_content,
        data.create_by,
        data.update_by
      ]);
      
      console.log(`✓ 成功插入记录: ${data.name}, ID: ${result.insertId}`);
    }
    
    console.log('\n✓ 所有测试数据插入完成！');
    console.log('请刷新培训记录页面查看列表数据。');
    
  } catch (error) {
    console.error('✗ 插入测试数据失败:', error.message);
  } finally {
    // 关闭数据库连接
    if (connection) {
      try {
        await connection.end();
        console.log('✓ 数据库连接已关闭');
      } catch (err) {
        console.error('✗ 关闭数据库连接失败:', err.message);
      }
    }
  }
}

// 执行添加测试数据函数
addTestData();