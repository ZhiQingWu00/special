const axios = require('axios');

// 测试档案管理API
async function testProfileAPI() {
    console.log('测试档案管理API...');
    
    try {
        // 1. 首先注册一个用户
        console.log('1. 注册用户...');
        const registerResponse = await axios.post('http://localhost:8080/api/auth/register', {
            username: 'testuser',
            password: 'testpassword'
        });
        
        if (!registerResponse.data.success) {
            console.error('注册失败:', registerResponse.data.message);
            // 可能是用户已存在，尝试登录
            console.log('尝试登录已有用户...');
        } else {
            console.log('注册成功');
        }
        
        // 2. 登录获取token
        console.log('2. 登录获取token...');
        const loginResponse = await axios.post('http://localhost:8080/api/auth/login', {
            username: 'testuser',
            password: 'testpassword'
        });
        
        if (!loginResponse.data.success) {
            console.error('登录失败:', loginResponse.data.message);
            return;
        }
        
        const token = loginResponse.data.token;
        console.log('登录成功，获取到token');
        
        // 设置请求头
        const headers = {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
        };
        
        // 2. 创建新档案
        console.log('2. 创建新档案...');
        const createResponse = await axios.post('http://localhost:8080/api/profile', {
            childName: '小明',
            age: 8,
            disabilityType: '["自闭症"]',
            preferences: '喜欢画画，听音乐',
            sensitivePoints: '噪音，陌生人接触',
            communicationMethods: '简单的手势和词语',
            otherInfo: '需要耐心引导'
        }, { headers });
        
        if (!createResponse.data.success) {
            console.error('创建档案失败:', createResponse.data.message);
            return;
        }
        
        const profileId = createResponse.data.data.id;
        console.log('创建档案成功，档案ID:', profileId);
        
        // 3. 获取所有档案
        console.log('3. 获取所有档案...');
        const getProfilesResponse = await axios.get('http://localhost:8080/api/profile', { headers });
        
        if (!getProfilesResponse.data.success) {
            console.error('获取档案列表失败:', getProfilesResponse.data.message);
            return;
        }
        
        console.log('获取档案列表成功，共', getProfilesResponse.data.data.length, '个档案');
        
        // 4. 获取单个档案
        console.log('4. 获取单个档案...');
        const getProfileResponse = await axios.get(`http://localhost:8080/api/profile/${profileId}`, { headers });
        
        if (!getProfileResponse.data.success) {
            console.error('获取档案失败:', getProfileResponse.data.message);
            return;
        }
        
        console.log('获取档案成功:', getProfileResponse.data.data.childName);
        
        // 5. 更新档案
        console.log('5. 更新档案...');
        const updateResponse = await axios.put(`http://localhost:8080/api/profile/${profileId}`, {
            childName: '小明（已更新）',
            age: 9,
            disabilityType: '["自闭症"]',
            preferences: '喜欢画画，听音乐，玩拼图',
            sensitivePoints: '噪音，陌生人接触',
            communicationMethods: '简单的手势和词语',
            otherInfo: '需要耐心引导，喜欢和小动物互动'
        }, { headers });
        
        if (!updateResponse.data.success) {
            console.error('更新档案失败:', updateResponse.data.message);
            return;
        }
        
        console.log('更新档案成功:', updateResponse.data.data.childName);
        
        // 6. 删除档案
        console.log('6. 删除档案...');
        const deleteResponse = await axios.delete(`http://localhost:8080/api/profile/${profileId}`, { headers });
        
        if (!deleteResponse.data.success) {
            console.error('删除档案失败:', deleteResponse.data.message);
            return;
        }
        
        console.log('删除档案成功');
        
        console.log('\n所有档案管理API测试通过！');
        
    } catch (error) {
        console.error('测试过程中发生错误:', error.message);
        if (error.response) {
            console.error('响应数据:', error.response.data);
        }
    }
}

// 运行测试
testProfileAPI();
