const mysql = require('mysql2/promise');

// 创建数据库连接
async function checkProfileData() {
    try {
        // 创建数据库连接
        const connection = await mysql.createConnection({
            host: 'localhost',
            user: 'root',
            password: '123456',
            database: 'special_children_volunteer'
        });
        
        console.log('成功连接到数据库');
        
        // 查询profile表中的所有记录
        const [rows, fields] = await connection.execute('SELECT * FROM profile');
        
        console.log('profile表中的记录:');
        console.table(rows);
        
        // 查询是否存在id为1的记录
        const [rowsById, fieldsById] = await connection.execute('SELECT * FROM profile WHERE id = ?', [1]);
        
        console.log(`\n是否存在id为1的记录: ${rowsById.length > 0}`);
        if (rowsById.length > 0) {
            console.log('记录详情:', rowsById[0]);
        }
        
        // 关闭连接
        await connection.end();
        console.log('\n数据库连接已关闭');
        
    } catch (error) {
        console.error('数据库连接或查询错误:', error);
    }
}

// 执行函数
checkProfileData();