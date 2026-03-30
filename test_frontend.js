// 简单的前端API测试脚本
const http = require('http');
const querystring = require('querystring');

// 测试登录API
function testLogin() {
  return new Promise((resolve, reject) => {
    const postData = querystring.stringify({
      username: 'test',
      password: 'test123'
    });

    const options = {
      hostname: 'localhost',
      port: 8080,
      path: '/api/auth/login',
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'Content-Length': Buffer.byteLength(postData)
      }
    };

    const req = http.request(options, (res) => {
      let data = '';

      res.on('data', (chunk) => {
        data += chunk;
      });

      res.on('end', () => {
        try {
          const response = JSON.parse(data);
          console.log('登录API测试结果:', response);
          if (response.success) {
            console.log('✓ 登录API测试通过');
            resolve(response.token);
          } else {
            console.log('✗ 登录API测试失败:', response.message);
            resolve(null);
          }
        } catch (error) {
          console.log('✗ 登录API测试失败: 解析响应失败', error.message);
          resolve(null);
        }
      });
    });

    req.on('error', (error) => {
      console.log('✗ 登录API测试失败:', error.message);
      resolve(null);
    });

    req.write(postData);
    req.end();
  });
}

// 测试获取用户信息API
function testUserInfo(token) {
  if (!token) {
    console.log('跳过用户信息API测试，因为没有获取到token');
    return Promise.resolve();
  }

  return new Promise((resolve, reject) => {
    const options = {
      hostname: 'localhost',
      port: 8080,
      path: '/api/user/current',
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    };

    const req = http.request(options, (res) => {
      let data = '';

      res.on('data', (chunk) => {
        data += chunk;
      });

      res.on('end', () => {
        try {
          const response = JSON.parse(data);
          console.log('用户信息API测试结果:', response);
          if (response.success) {
            console.log('✓ 用户信息API测试通过');
          } else {
            console.log('✗ 用户信息API测试失败:', response.message);
          }
        } catch (error) {
          console.log('✗ 用户信息API测试失败: 解析响应失败', error.message);
        }
        resolve();
      });
    });

    req.on('error', (error) => {
      console.log('✗ 用户信息API测试失败:', error.message);
      resolve();
    });

    req.end();
  });
}

// 运行测试
async function runTests() {
  console.log('开始测试前端API连接...');
  const token = await testLogin();
  await testUserInfo(token);
  console.log('测试完成');
}

runTests();