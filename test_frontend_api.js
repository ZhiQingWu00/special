const axios = require('axios');

// 测试前端API调用
async function testFrontendAPI() {
  try {
    console.log('测试1: 直接调用后端API (http://localhost:8080/api/profile)');
    const directResponse = await axios.get('http://localhost:8080/api/profile', {
      headers: {
        'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0ZXN0dXNlcjQiLCJleHAiOjE3NjAxMDQ2MTUsImlhdCI6MTc2MDA2ODYxNX0.hfV67q7S4K6YjZ2GQ1aX8zQw9E2r3T4y5U6i7O8P9aBcDeFgHiJkLmNoPqRsTuVwXyZaBcDeFgHiJk'
      }
    });
    console.log('✓ 直接调用成功，返回数据:', directResponse.data);
    
    console.log('\n测试2: 通过前端代理调用API (http://localhost:3000/api/profile)');
    const proxyResponse = await axios.get('http://localhost:3000/api/profile', {
      headers: {
        'Authorization': 'Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0ZXN0dXNlcjQiLCJleHAiOjE3NjAxMDQ2MTUsImlhdCI6MTc2MDA2ODYxNX0.hfV67q7S4K6YjZ2GQ1aX8zQw9E2r3T4y5U6i7O8P9aBcDeFgHiJkLmNoPqRsTuVwXyZaBcDeFgHiJk'
      }
    });
    console.log('✓ 通过代理调用成功，返回数据:', proxyResponse.data);
    
  } catch (error) {
    console.error('测试失败:', error.message);
    if (error.response) {
      console.error('错误响应状态码:', error.response.status);
      console.error('错误响应数据:', error.response.data);
    } else if (error.request) {
      console.error('没有收到响应:', error.request);
    }
  }
}

// 运行测试
testFrontendAPI();
