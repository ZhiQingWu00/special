const axios = require('axios');

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 10000
});

// 测试情景模拟API
async function runTests() {
  try {
    console.log('=== 开始测试情景模拟API ===\n');

    // 1. 注册新用户
    console.log('1. 注册新用户...');
    let token, userId;
    try {
      const registerResponse = await instance.post('/api/auth/register', {
        username: 'testuser_new',
        password: '123456'
      });
      console.log('注册响应:', registerResponse.data);
      
      if (registerResponse.data.success) {
        // 注册成功，直接使用返回的token
        token = registerResponse.data.token;
        userId = registerResponse.data.userInfo ? registerResponse.data.userInfo.id : null;
        console.log('注册成功，token:', token);
      } else {
        // 注册失败，可能是用户已存在，尝试登录
        console.log('注册失败，使用现有用户登录...');
        // 2. 登录获取token
        console.log('2. 登录获取token...');
        const loginResponse = await instance.post('/api/auth/login', {
          username: 'testuser_new',
          password: '123456'
        });
        console.log('登录响应:', loginResponse.data);
        
        if (loginResponse.data.success) {
          token = loginResponse.data.token;
          userId = loginResponse.data.userInfo ? loginResponse.data.userInfo.id : null;
          console.log('登录成功，token:', token);
        } else {
          console.log('登录也失败了，退出测试');
          return;
        }
      }
    } catch (error) {
      console.error('❌ 认证请求失败:', error);
      if (error.response) {
        console.error('响应数据:', error.response.data);
        console.error('响应状态:', error.response.status);
      }
      return;
    }
    
    // 设置token到请求头
    instance.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    
    // 如果没有从登录/注册响应中获取到userId，则调用API获取
    if (!userId) {
      console.log('\n2. 获取当前用户信息...');
      const userResponse = await instance.get('/api/user/current');
      userId = userResponse.data.id;
      console.log('用户信息:', userResponse.data);
    } else {
      console.log('\n2. 用户信息已从认证响应中获取');
    }
    
    // 3. 获取情景列表
    console.log('\n3. 获取情景列表...');
    const scenariosResponse = await instance.get('/api/simulation');
    console.log('情景列表:', scenariosResponse.data);
    
    // 4. 创建新的情景
    console.log('\n4. 创建新的情景...');
    const newScenario = {
      title: '测试情景',
      description: '这是一个测试情景描述',
      type: '社交互动',
      options: ['选项1', '选项2', '选项3', '选项4'],
      correctAnswer: 0,
      explanation: '这是正确答案的解析',
      bestPractice: '最佳实践建议'
    };
    const createResponse = await instance.post('/api/simulation', newScenario);
    console.log('创建成功，新情景:', createResponse.data);
    const scenarioId = createResponse.data.id;
    
    // 5. 获取情景详情
    console.log('\n5. 获取情景详情...');
    const scenarioDetailResponse = await instance.get(`/api/simulation/${scenarioId}`);
    console.log('情景详情:', scenarioDetailResponse.data);
    
    // 6. 创建模拟记录
    console.log('\n6. 创建模拟记录...');
    const simulationRecord = {
      userId: userId,
      scenarioId: scenarioId,
      selectedOption: 1,
      isCorrect: false
    };
    const recordResponse = await instance.post('/api/simulation/records', simulationRecord);
    console.log('创建成功，模拟记录:', recordResponse.data);
    
    // 7. 获取用户的模拟记录
    console.log('\n7. 获取用户的模拟记录...');
    const recordsResponse = await instance.get(`/api/simulation/records/user/${userId}`);
    console.log('用户模拟记录:', recordsResponse.data);
    
    console.log('\n✅ 所有测试成功完成！');
  } catch (error) {
    console.error('❌ 测试失败:', error.response ? error.response.data : error.message);
  }
}

// 运行测试
runTests();