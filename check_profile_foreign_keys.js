const mysql = require('mysql2/promise');

// 创建数据库连接
async function checkProfileFullStructure() {
    try {
        // 创建数据库连接
        const connection = await mysql.createConnection({
            host: 'localhost',
            user: 'root',
            password: '123456',
            database: 'special_children_volunteer'
        });
        
        console.log('成功连接到数据库');
        
        // 查询profile表的外键约束
        const [foreignKeys, fkFields] = await connection.execute(
            'SELECT COLUMN_NAME, REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE ' +
            'WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND REFERENCED_TABLE_NAME IS NOT NULL',
            ['special_children_volunteer', 'profile']
        );
        
        console.log('profile表的外键约束:');
        console.table(foreignKeys);
        
        // 关闭连接
        await connection.end();
        console.log('\n数据库连接已关闭');
        
    } catch (error) {
        console.error('数据库连接或查询错误:', error);
    }
}

// 执行函数
checkProfileFullStructure();