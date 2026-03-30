const axios = require('axios');

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 测试用户信息
const testUser = {
  username: 'testuser4',
  password: 'password123'
};

// 测试档案数据
const testArchive = {
  childName: '测试儿童',
  age: 8,
  disabilityType: JSON.stringify(['自闭症']),
  communicationMethods: JSON.stringify(['手势', '图片']),
  preferences: JSON.stringify(['画画', '听音乐']),
  sensitivePoints: JSON.stringify(['噪音', '陌生人']),
  otherInfo: '测试档案信息'
};

// 保存token和档案ID
let token = '';
let archiveId = '';

// 测试函数
async function runTests() {
  console.log('开始测试档案管理API...');
  
  try {
    // 1. 登录获取token
    console.log('\n1. 测试登录API...');
    const loginResponse = await instance.post('/api/auth/login', testUser);
    if (loginResponse.data.success) {
      token = loginResponse.data.token;
      console.log('✓ 登录成功，获取到token');
      instance.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    } else {
      console.log('✗ 登录失败:', loginResponse.data.message);
      return;
    }
    
    // 2. 创建档案
    console.log('\n2. 测试创建档案API...');
    const createResponse = await instance.post('/api/profile', testArchive);
    if (createResponse.data.success) {
      archiveId = createResponse.data.data.id;
      console.log('✓ 创建档案成功，档案ID:', archiveId);
    } else {
      console.log('✗ 创建档案失败:', createResponse.data.message);
      return;
    }
    
    // 3. 获取档案列表
    console.log('\n3. 测试获取档案列表API...');
    const listResponse = await instance.get('/api/profile');
    if (listResponse.data.success) {
      console.log('✓ 获取档案列表成功，共', listResponse.data.data.length, '条记录');
      console.log('  档案列表:', JSON.stringify(listResponse.data.data, null, 2));
    } else {
      console.log('✗ 获取档案列表失败:', listResponse.data.message);
      return;
    }
    
    // 4. 获取单个档案
    console.log('\n4. 测试获取单个档案API...');
    const singleResponse = await instance.get(`/api/profile/${archiveId}`);
    if (singleResponse.data.success) {
      console.log('✓ 获取单个档案成功:', JSON.stringify(singleResponse.data.data, null, 2));
    } else {
      console.log('✗ 获取单个档案失败:', singleResponse.data.message);
      return;
    }
    
    // 5. 更新档案
    console.log('\n5. 测试更新档案API...');
    const updateData = {
      ...testArchive,
      childName: '更新后的测试儿童',
      disabilityType: JSON.stringify(['自闭症', '语言障碍']),
      communicationMethods: JSON.stringify(['手势', '图片', '简单语言'])
    };
    const updateResponse = await instance.put(`/api/profile/${archiveId}`, updateData);
    if (updateResponse.data.success) {
      console.log('✓ 更新档案成功:', JSON.stringify(updateResponse.data.data, null, 2));
    } else {
      console.log('✗ 更新档案失败:', updateResponse.data.message);
      return;
    }
    
    // 6. 删除档案
    console.log('\n6. 测试删除档案API...');
    const deleteResponse = await instance.delete(`/api/profile/${archiveId}`);
    if (deleteResponse.data.success) {
      console.log('✓ 删除档案成功');
    } else {
      console.log('✗ 删除档案失败:', deleteResponse.data.message);
      return;
    }
    
    console.log('\n✓ 所有测试通过！档案管理API功能正常工作。');
    
  } catch (error) {
    console.error('测试过程中发生错误:', error.message);
    if (error.response) {
      console.error('错误响应数据:', error.response.data);
    }
  }
}

// 运行测试
runTests();
