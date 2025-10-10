// 显示saas_training_record表结构的脚本
const mysql = require('mysql2');

// 连接配置
const connection = mysql.createConnection({
    host: 'localhost',     // MySQL主机地址
    user: 'root',          // MySQL用户名
    password: 'dianjisoft',  // MySQL密码
    port: 3306,            // MySQL端口号
    database: 'ry-vue'     // 项目数据库名
});

console.log('🔍 查询saas_training_record表结构');
console.log('正在连接到数据库...');

connection.connect((err) => {
    if (err) {
        console.error('❌ 连接数据库失败: ', err);
        return;
    }
    
    console.log('✅ 成功连接到数据库！\n');
    
    // 查询表结构
    connection.query('DESCRIBE saas_training_record', (err, results) => {
        if (err) {
            console.error('❌ 查询表结构失败: ', err);
        } else {
            console.log('📊 saas_training_record表完整结构:');
            console.log('+------------------+--------------+------+-----+---------+----------------+');
            console.log('| 列名             | 数据类型     | 允许空 | 键  | 默认值  | 额外信息       |');
            console.log('+------------------+--------------+------+-----+---------+----------------+');
            
            results.forEach(row => {
                console.log(
                    `| ${row.Field.padEnd(16)} | ${row.Type.padEnd(12)} | ${row.Null.padEnd(6)} | ${row.Key.padEnd(3)} | ${(row.Default || '').padEnd(7)} | ${row.Extra.padEnd(14)} |`
                );
            });
            
            console.log('+------------------+--------------+------+-----+---------+----------------+');
            
            // 特别关注start_time字段
            const startTimeField = results.find(row => row.Field === 'start_time');
            if (startTimeField) {
                console.log('\n🔍 start_time字段详情:');
                console.log(`- 数据类型: ${startTimeField.Type}`);
                console.log(`- 允许空值: ${startTimeField.Null}`);
                console.log(`- 默认值: ${startTimeField.Default || '无'}`);
                console.log(`- 是否为主键: ${startTimeField.Key === 'PRI' ? '是' : '否'}`);
            }
        }
        
        // 关闭连接
        connection.end((err) => {
            if (err) {
                console.error('❌ 关闭连接失败: ', err);
            } else {
                console.log('\n✅ MySQL连接已关闭');
            }
        });
    });
});