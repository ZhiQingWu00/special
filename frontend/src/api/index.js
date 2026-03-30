import axios from 'axios';
import { message } from 'ant-design-vue';
import router from '../router';

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:8081',
  timeout: 10000
});

// 请求拦截器
instance.interceptors.request.use(
  config => {
    // 打印请求信息用于调试
    console.log('发送请求:', config.method, config.url, config.data);
    
    // 从localStorage获取token
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    console.error('请求错误:', error);
    return Promise.reject(error);
  }
);

// 响应拦截器
instance.interceptors.response.use(
  response => {
    // 打印响应信息用于调试
    console.log('收到响应:', response.status, response.config.url, response.data);
    return response.data;
  },
  error => {
    if (error.response) {
      console.error('请求失败，状态码：', error.response.status);
      console.error('请求失败，响应数据：', error.response.data);
      
      // 处理不同的错误状态码
      switch (error.response.status) {
        case 401:
          // 未授权，跳转到登录页
          console.error('登录已过期，请重新登录');
          message.error('登录已过期，请重新登录');
          router.push('/login');
          break;
        case 403:
          message.error('没有操作权限');
          break;
        case 404:
          message.error('请求的资源不存在');
          break;
        case 500:
          message.error('服务器内部错误');
          break;
        default:
          message.error('请求失败：' + (error.response.data.message || error.message));
      }
    } else if (error.request) {
      console.error('网络请求超时，请检查网络连接');
      message.error('网络请求超时，请检查网络连接');
    } else {
      console.error('请求配置错误：', error.message);
      message.error('请求配置错误：' + error.message);
    }
    return Promise.reject(error);
  }
);

// API调用函数
export default {
  // 认证相关API
  webLogin(data) {
    return instance.post('/api/admin/auth/login', data);
  },
  webRegisterInvite(data) {
    return instance.post('/api/admin/auth/register-invite', data);
  },
  login() {
    return Promise.reject(new Error('旧登录接口已下线，请使用 webLogin'));
  },
  register() {
    return Promise.reject(new Error('旧注册接口已下线，请使用 webRegisterInvite'));
  },
  
  // 档案管理相关API
  getArchivesList(params) {
    return instance.get('/api/admin/profile', { params });
  },
  getArchive(id) {
    return instance.get(`/api/admin/profile/${id}`);
  },
  createArchive(data) {
    return instance.post('/api/admin/profile', data);
  },
  updateArchive(id, data) {
    return instance.put(`/api/admin/profile/${id}`, data);
  },
  deleteArchive(id) {
    return instance.delete(`/api/admin/profile/${id}`);
  },

  // 信息库相关API
  getInformationCategories() {
    return instance.get('/api/admin/library/categories');
  },
  getInformationList(params) {
    return instance.get('/api/admin/library', { params });
  },
  getInformationDetail(id) {
    return instance.get(`/api/admin/library/${id}`);
  },
  getRecommendedInformation(disabilityType) {
    return instance.get('/api/admin/library/recommend', { params: { disabilityType } });
  },
  createInformation(data) {
    return instance.post('/api/admin/library', data);
  },
  updateInformation(id, data) {
    return instance.put(`/api/admin/library/${id}`, data);
  },
  deleteInformation(id) {
    return instance.delete(`/api/admin/library/${id}`);
  },
  
  // 个人资料相关API
  getUserProfile() {
    return instance.get('/api/admin/user/current');
  },
  updateUserProfile(data) {
    return instance.get('/api/admin/user/current').then((user) => {
      const userId = user?.id || user?.data?.id;
      if (!userId) {
        throw new Error('无法获取当前用户ID');
      }
      return instance.put(`/api/admin/user/${userId}`, data);
    });
  },
  // 获取当前用户信息
  getCurrentUser() {
    return instance.get('/api/admin/user/current');
  },
  // 更新当前用户信息
  updateCurrentUser(id, data) {
    return instance.put(`/api/admin/user/${id}`, data);
  },
  // 修改用户密码
  updateUserPassword(id, data) {
    return instance.put(`/api/admin/user/${id}/password`, {}, { params: data });
  },
  // 上传用户头像
  uploadUserAvatar(data) {
    return instance.post('/api/admin/user/avatar', data, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },
  
  // 情景模拟相关API
  getScenarioList() {
    return instance.get('/api/admin/simulation');
  },
  getScenarioDetail(id) {
    return instance.get(`/api/admin/simulation/${id}`);
  },
  getScenariosByType(type) {
    return instance.get(`/api/admin/simulation/type/${type}`);
  },
  createScenario(data) {
    return instance.post('/api/admin/simulation', data);
  },
  updateScenario(id, data) {
    return instance.put(`/api/admin/simulation/${id}`, data);
  },
  deleteScenario(id) {
    return instance.delete(`/api/admin/simulation/${id}`);
  },
  createSimulationRecord(data) {
    return instance.post('/api/admin/simulation/records', data);
  },
  getSimulationRecordsByUserId(userId) {
    return instance.get(`/api/admin/simulation/records/user/${userId}`);
  },
  
  // 服务日志相关API
  getServiceLogs() {
    return instance.get('/api/admin/logs');
  },
  getCurrentUserServiceLogs(pageNum = 1, pageSize = 10) {
    return instance.get('/api/admin/logs/user', {
      params: {
        pageNum,
        pageSize
      }
    });
  },
  getServiceLogsByProfileId(profileId) {
    return instance.get(`/api/admin/logs/profile/${profileId}`);
  },
  getServiceLogsByDateRange(startDate, endDate) {
    return instance.get('/api/admin/logs/date-range', { params: { startDate, endDate } });
  },
  getServiceLogDetail(id) {
    return instance.get(`/api/admin/logs/${id}`);
  },
  createServiceLog(data) {
    return instance.post('/api/admin/logs', data);
  },
  updateServiceLog(id, data) {
    return instance.put(`/api/admin/logs/${id}`, data);
  },
  deleteServiceLog(id) {
    return instance.delete(`/api/admin/logs/${id}`);
  },
  
  // 效果反馈相关API
  createFeedback(data) {
    return instance.post('/api/admin/feedback', data);
  },
  getFeedbackStats(informationId) {
    return instance.get(`/api/admin/feedback/stats/${informationId}`);
  },
  checkUserFeedback(userId, informationId) {
    return instance.get('/api/admin/feedback/check', { params: { userId, informationId } });
  },
  
  // 成长轨迹相关API
  getGrowthTrack() {
    return instance.get('/api/admin/growth-track/user');
  },
  getDailyStats() {
    return instance.get('/api/admin/growth-track/daily-stats');
  },
  getProgressStats() {
    return instance.get('/api/admin/growth-track/progress-stats');
  }
};