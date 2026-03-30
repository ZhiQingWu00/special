const axios = require('axios');

async function testAPI() {
  try {
    console.log('=== 测试API修复 ===');
    
    // 1. 登录获取token
    console.log('\n测试1: 登录获取token');
    const loginResponse = await axios.post('http://localhost:8080/api/auth/login', {
      username: 'testuser2',
      password: '123456'
    });
    
    if (loginResponse.data.success) {
      console.log('✓ 登录成功，token:', loginResponse.data.token);
      const token = loginResponse.data.token;
      
      // 2. 测试GET /api/logs/user接口
      console.log('\n测试2: 调用GET /api/logs/user接口');
      const logsResponse = await axios.get('http://localhost:8080/api/logs/user', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      console.log('✓ GET /api/logs/user请求成功');
      console.log('返回的日志数量:', logsResponse.data.length);
      
      // 3. 测试POST /api/logs接口
      console.log('\n测试3: 调用POST /api/logs接口');
      const postLogResponse = await axios.post('http://localhost:8080/api/logs', {
        profileId: 10,
        serviceDate: '2023-10-01',
        activities: '这是一个测试服务日志',
        positiveBehaviors: '积极参与',
        challenges: '无',
        reflections: '测试反思'
      }, {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      
      console.log('✓ POST /api/logs请求成功');
      console.log('创建的日志:', postLogResponse.data);
      
      // 4. 再次调用GET /api/logs/user验证是否新增了日志
      console.log('\n测试4: 再次调用GET /api/logs/user接口验证新增日志');
      const updatedLogsResponse = await axios.get('http://localhost:8080/api/logs/user', {
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });
      console.log('✓ GET /api/logs/user请求成功');
      console.log('更新后的日志数量:', updatedLogsResponse.data.length);
      
      if (updatedLogsResponse.data.length > logsResponse.data.length) {
        console.log('✓ 日志成功新增');
      } else {
        console.log('✗ 日志新增失败');
      }
      
    } else {
      console.log('✗ 登录失败:', loginResponse.data.message);
    }
    
  } catch (error) {
    console.error('✗ 测试过程中发生错误:', error.message);
    if (error.response) {
      console.error('响应状态:', error.response.status);
      console.error('响应数据:', error.response.data);
    }
  }
}

testAPI();