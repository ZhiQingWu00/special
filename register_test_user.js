const axios = require('axios');

// 配置axios实例
const api = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 注册测试用户
async function register() {
  try {
      // 注册新用户
      const response = await api.post('/api/auth/register', {
        username: 'testuser2',
        password: '123456'
    });
    console.log('注册成功:', response.data);
  } catch (error) {
    console.error('注册失败:', error.message);
    if (error.response) {
      console.error('错误响应数据:', error.response.data);
      console.error('错误状态码:', error.response.status);
    }
  }
}

// 运行注册
register();