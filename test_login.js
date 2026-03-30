const axios = require('axios');

// 配置axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 测试登录功能
async function testLogin() {
  try {
    // 使用已注册的用户登录
    console.log('正在登录...');
    const loginResponse = await api.post('/api/auth/login', {
      username: 'testuser2',
      password: '123456'
    });
    
    console.log('登录响应状态码:', loginResponse.status);
    console.log('登录响应:', loginResponse.data);
    
    if (loginResponse.data.success && loginResponse.data.token) {
      const token = loginResponse.data.token;
      console.log('获取到token:', token);
      
      // 使用token访问需要认证的API
      api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      
      console.log('\n使用token访问服务日志API...');
      const logsResponse = await api.get('/api/logs/user');
      console.log('服务日志API响应:', logsResponse.data);
      
      console.log('\n使用token访问档案管理API...');
      const archivesResponse = await api.get('/api/profile');
      console.log('档案管理API响应:', archivesResponse.data);
    } else {
      console.error('登录失败，未获取到token');
      if (loginResponse.data.message) {
        console.error('登录失败原因:', loginResponse.data.message);
      }
    }
  } catch (error) {
    console.error('测试失败:', error.message);
    if (error.response) {
      console.error('错误响应状态码:', error.response.status);
      console.error('错误响应数据:', JSON.stringify(error.response.data, null, 2));
    } else if (error.request) {
      console.error('请求已发送但没有收到响应:', error.request);
    } else {
      console.error('请求配置错误:', error.config);
    }
  }
}

// 运行测试
testLogin();
