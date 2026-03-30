// 测试推荐功能API的脚本
const axios = require('axios');

// 测试后端API调用
async function testRecommendationAPI() {
    try {
        // 直接测试推荐功能API，不需要登录和获取用户档案
        // 使用一个示例障碍类型进行测试
        const disabilityType = 'autism';
        
        // 注意：如果API需要认证，这里需要先登录获取token
        // 由于当前测试环境的问题，先尝试不使用token调用
        const recommendResponse = await axios.get('http://localhost:8080/api/library/recommend', {
            params: {
                disabilityType: disabilityType
            }
        });
        
        console.log('获取到推荐信息:', recommendResponse.data);
        console.log('推荐功能API测试成功！');
        
    } catch (error) {
        if (error.response) {
            // 服务器返回了错误响应
            console.error('API调用失败，状态码:', error.response.status);
            console.error('错误信息:', error.response.data);
        } else if (error.request) {
            // 请求已发送但没有收到响应
            console.error('没有收到服务器响应:', error.request);
        } else {
            // 请求配置错误
            console.error('请求配置错误:', error.message);
        }
    }
}

testRecommendationAPI();