const mysql = require('mysql2/promise');

async function checkUsers() {
  try {
    // 创建数据库连接
    const connection = await mysql.createConnection({
      host: 'localhost',
      user: 'root',
      password: '123456',
      database: 'special_children_volunteer'
    });
    
    // 查询用户信息
    console.log('=== 数据库中的用户信息 ===');
    const [users] = await connection.execute('SELECT id, username, password FROM user');
    
    if (users.length > 0) {
      users.forEach(user => {
        console.log(`ID: ${user.id}, 用户名: ${user.username}, 密码: ${user.password}`);
      });
    } else {
      console.log('数据库中没有用户信息');
    }
    
    // 查询角色信息
    console.log('\n=== 数据库中的角色信息 ===');
    const [roles] = await connection.execute('SELECT id, name FROM role');
    
    if (roles.length > 0) {
      roles.forEach(role => {
        console.log(`ID: ${role.id}, 角色名称: ${role.name}`);
      });
    } else {
      console.log('数据库中没有角色信息');
    }
    
    // 查询用户角色关联信息
    console.log('\n=== 用户角色关联信息 ===');
    const [userRoles] = await connection.execute(
      'SELECT u.username, r.name as role_name FROM user u JOIN user_role ur ON u.id = ur.user_id JOIN role r ON ur.role_id = r.id'
    );
    
    if (userRoles.length > 0) {
      userRoles.forEach(userRole => {
        console.log(`用户: ${userRole.username}, 角色: ${userRole.role_name}`);
      });
    } else {
      console.log('没有用户角色关联信息');
    }
    
    // 关闭连接
    await connection.end();
    
  } catch (error) {
    console.error('查询数据库时出错:', error.message);
  }
}

checkUsers();