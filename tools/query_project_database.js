// 项目数据库查询测试脚本
const mysql = require('mysql2');

// 连接配置（已根据提供的信息设置）
const connection = mysql.createConnection({
    host: 'localhost',     // MySQL主机地址
    user: 'root',          // MySQL用户名
    password: 'dianjisoft',  // MySQL密码
    port: 3306,            // MySQL端口号
    database: 'ry-vue'     // 项目数据库名
});

console.log('🔍 项目数据库查询测试脚本');
console.log(`连接配置：主机=${connection.config.host}，端口=${connection.config.port}，用户名=${connection.config.user}，数据库=${connection.config.database}`);
console.log('正在连接到数据库...\n');

try {
    connection.connect((err) => {
        if (err) {
            console.error('❌ 连接数据库失败: ', err);
            return;
        }
        
        console.log('✅ 成功连接到 ry-vue 数据库！\n');
        
        // 查询数据库中的所有表
        console.log('📋 查询数据库中的表列表...');
        connection.query('SHOW TABLES', (err, results) => {
            if (err) {
                console.error('❌ 查询表失败: ', err);
            } else {
                console.log(`\n✅ 找到 ${results.length} 个表:`);
                results.forEach((table, index) => {
                    // 表名在不同MySQL版本中可能有不同的键名
                    const tableName = table[`Tables_in_${connection.config.database}`] || Object.values(table)[0];
                    console.log(`${index + 1}. ${tableName}`);
                });
                
                // 查询一个简单表的前5条记录（选择一个可能存在的简单表）
                console.log('\n📊 查询用户表的前5条记录...');
                connection.query('SELECT * FROM sys_user LIMIT 5', (err, userResults) => {
                    if (err) {
                        console.log('❌ 查询用户表失败，可能表名不同，请根据实际表名修改查询语句');
                        console.log('错误信息: ', err.message);
                    } else {
                        console.log(`\n✅ 用户表前5条记录:`);
                        userResults.forEach((user, index) => {
                            console.log(`${index + 1}. 用户ID: ${user.user_id}, 用户名: ${user.user_name}, 昵称: ${user.nick_name}`);
                        });
                    }
                    
                    // 执行简单的计数查询
                    console.log('\n🔢 统计用户总数...');
                    connection.query('SELECT COUNT(*) AS user_count FROM sys_user', (err, countResults) => {
                        if (err) {
                            console.log('❌ 统计用户失败: ', err.message);
                        } else {
                            console.log(`\n✅ 数据库中共有 ${countResults[0].user_count} 个用户`);
                        }
                        
                        // 关闭连接
                        connection.end((err) => {
                            if (err) {
                                console.error('❌ 关闭连接失败: ', err);
                            } else {
                                console.log('\n✅ MySQL连接已关闭');
                                console.log('\n🎉 测试完成！您的MySQL连接和查询功能正常工作。');
                            }
                        });
                    });
                });
            }
        });
    });
} catch (error) {
    console.error('❌ 发生错误: ', error);
}