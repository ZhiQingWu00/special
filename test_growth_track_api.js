const axios = require('axios');

// 从登录测试中获取的token
const token = 'eyJhbGciOiJIUzUxMiJ9.eyJzdWJqZWN0IjoidGVzdHVzZXIyIiwidXNlcklkIjo0LCJzdWIiOiJ0ZXN0dXNlcjIiLCJpYXQiOjE3NjU2MTY4MDcsImV4cCI6MTc2NTcwMzIwN30.aWRD31ROdMh8O6gJrMqYBYqnnJ6bMpcAXALlmUpIZ6XIERkN4umhMArGqWxe4bI4UrxVYC0DqfQMQmzV_Sks1Q';

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8080',
  headers: {
    'Authorization': `Bearer ${token}`
  }
});

// 测试成长轨迹API
async function testGrowthTrackAPI() {
  try {
    console.log('测试成长轨迹API...');
    const response = await instance.get('/api/growth-track/user');
    console.log('测试成功:', response.data);
  } catch (error) {
    console.log('测试失败:', error.message);
    if (error.response) {
      console.log('错误响应数据:', error.response.data);
      console.log('错误状态码:', error.response.status);
    }
  }
}

// 测试每日统计API
async function testDailyStatsAPI() {
  try {
    console.log('\n测试每日统计API...');
    const response = await instance.get('/api/growth-track/daily-stats');
    console.log('测试成功:', response.data);
  } catch (error) {
    console.log('测试失败:', error.message);
    if (error.response) {
      console.log('错误响应数据:', error.response.data);
      console.log('错误状态码:', error.response.status);
    }
  }
}

// 测试进度统计API
async function testProgressStatsAPI() {
  try {
    console.log('\n测试进度统计API...');
    const response = await instance.get('/api/growth-track/progress-stats');
    console.log('测试成功:', response.data);
  } catch (error) {
    console.log('测试失败:', error.message);
    if (error.response) {
      console.log('错误响应数据:', error.response.data);
      console.log('错误状态码:', error.response.status);
    }
  }
}

// 运行所有测试
async function runTests() {
  await testGrowthTrackAPI();
  await testDailyStatsAPI();
  await testProgressStatsAPI();
}

runTests();