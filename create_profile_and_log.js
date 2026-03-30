const mysql = require('mysql2/promise');

// 创建数据库连接
async function createProfileAndTestLog() {
    try {
        // 创建数据库连接
        const connection = await mysql.createConnection({
            host: 'localhost',
            user: 'root',
            password: '123456',
            database: 'special_children_volunteer'
        });
        
        console.log('成功连接到数据库');
        
        // 1. 先从user表获取一个id（比如testuser2的id）
        const [userRows, userFields] = await connection.execute(
            'SELECT id FROM user WHERE username = ?',
            ['testuser2']
        );
        
        if (userRows.length === 0) {
            console.error('没有找到testuser2用户');
            await connection.end();
            return;
        }
        
        const userId = userRows[0].id;
        console.log(`获取到testuser2的id: ${userId}`);
        
        // 2. 创建一个profile记录
        const [profileResult] = await connection.execute(
            'INSERT INTO profile (user_id, child_name, age, disability_type) VALUES (?, ?, ?, ?)',
            [userId, '测试儿童', 8, JSON.stringify(['自闭症'])]
        );
        
        const profileId = profileResult.insertId;
        console.log(`创建了profile记录，id: ${profileId}`);
        
        // 3. 测试创建service_log记录
        const [logResult] = await connection.execute(
            'INSERT INTO service_log (user_id, profile_id, service_date, activities) VALUES (?, ?, ?, ?)',
            [userId, profileId, '2023-10-01', '这是一个测试服务日志']
        );
        
        console.log(`成功创建了service_log记录，id: ${logResult.insertId}`);
        
        // 关闭连接
        await connection.end();
        console.log('\n数据库连接已关闭');
        
    } catch (error) {
        console.error('数据库连接或查询错误:', error);
    }
}

// 执行函数
createProfileAndTestLog();