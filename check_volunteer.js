const mysql = require('mysql2/promise');

// 创建数据库连接
async function checkVolunteerTable() {
    try {
        // 创建数据库连接
        const connection = await mysql.createConnection({
            host: 'localhost',
            user: 'root',
            password: '123456',
            database: 'special_children_volunteer'
        });
        
        console.log('成功连接到数据库');
        
        // 查询volunteer表中的所有记录
        const [rows, fields] = await connection.execute('SELECT * FROM volunteer');
        
        console.log('volunteer表中的记录:');
        console.table(rows);
        
        // 关闭连接
        await connection.end();
        console.log('\n数据库连接已关闭');
        
    } catch (error) {
        console.error('数据库连接或查询错误:', error);
    }
}

// 执行函数
checkVolunteerTable();