// 完善saas_training_record表中缺失的字段
const mysql = require('mysql2/promise');

// 连接配置
const config = {
  host: 'localhost',
  user: 'root',
  password: 'dianjisoft',
  database: 'ry-vue'
};

// 打印分隔线，增强可读性
function printSeparator() {
  console.log('\n' + '='.repeat(60) + '\n');
}

// 添加缺失字段的函数
async function addMissingFields() {
  let connection;
  
  try {
    // 1. 连接到数据库
    console.log('📋 连接到MySQL数据库...');
    connection = await mysql.createConnection(config);
    console.log('✅ 数据库连接成功！');
    
    // 2. 先检查表的当前结构
    printSeparator();
    console.log('📋 检查表的当前结构');
    const describeSql = `DESCRIBE saas_training_record`;
    const [currentColumns] = await connection.execute(describeSql);
    
    console.log('✅ 当前表结构:');
    currentColumns.forEach(col => {
      console.log(`  ${col.Field}: ${col.Type} ${col.Key === 'PRI' ? '(主键)' : ''}`);
    });
    
    // 3. 检查并添加缺失的字段
    printSeparator();
    console.log('📋 检查并添加缺失的字段');
    
    // 定义需要添加的字段
    const fieldsToAdd = [
      {
        name: 'training_time',
        type: 'datetime',
        comment: '培训时间'
      },
      {
        name: 'training_content',
        type: 'text',
        comment: '培训内容'
      },
      {
        name: 'create_time',
        type: 'datetime',
        comment: '创建时间'
      },
      {
        name: 'update_time',
        type: 'datetime',
        comment: '更新时间'
      },
      {
        name: 'create_by',
        type: 'varchar(64)',
        comment: '创建人'
      },
      {
        name: 'update_by',
        type: 'varchar(64)',
        comment: '更新人'
      }
    ];
    
    // 检查每个字段是否存在
    const existingFields = currentColumns.map(col => col.Field.toLowerCase());
    
    for (const field of fieldsToAdd) {
      if (!existingFields.includes(field.name.toLowerCase())) {
        // 添加缺失的字段
        try {
          const addFieldSql = `ALTER TABLE saas_training_record 
                             ADD COLUMN \`${field.name}\` ${field.type} COMMENT '${field.comment}'`;
          
          console.log(`🔧 添加字段: ${field.name} (${field.type}) - ${field.comment}`);
          await connection.execute(addFieldSql);
          console.log(`✅ 成功添加字段: ${field.name}`);
        } catch (error) {
          console.error(`❌ 添加字段失败: ${field.name}`, error.message);
        }
      } else {
        console.log(`ℹ️  字段已存在: ${field.name}`);
      }
    }
    
    // 4. 再次检查表结构，验证添加结果
    printSeparator();
    console.log('📋 验证添加后的表结构');
    const [updatedColumns] = await connection.execute(describeSql);
    
    console.log('✅ 更新后的表结构:');
    updatedColumns.forEach(col => {
      console.log(`  ${col.Field}: ${col.Type} ${col.Key === 'PRI' ? '(主键)' : ''}`);
    });
    
    printSeparator();
    console.log('🎉 表字段完善完成！已添加所有缺失的字段。');
    
  } catch (error) {
    console.error('❌ 操作失败:', error.message);
    console.error('错误详情:', {
      code: error.code,
      errno: error.errno,
      sqlState: error.sqlState
    });
  } finally {
    // 关闭数据库连接
    if (connection) {
      await connection.end();
      console.log('✅ 数据库连接已关闭');
    }
  }
}

// 运行添加字段的操作
addMissingFields();