<template>
  <div class="home-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>特殊儿童服务志愿者平台</h1>
      <p>专业的特殊儿童服务管理系统</p>
      <div class="header-divider"></div>
    </div>

    <!-- 快速导航 -->
    <a-row :gutter="[24, 24]" class="quick-nav">
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/archives')">
          <div class="nav-card-content">
            <div class="nav-icon archive-icon">📁</div>
            <div class="nav-info">
              <h3>档案管理</h3>
              <p>管理儿童档案信息</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/information')">
          <div class="nav-card-content">
            <div class="nav-icon info-icon">📚</div>
            <div class="nav-info">
              <h3>信息库</h3>
              <p>查看专业知识和资讯</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/simulation')">
          <div class="nav-card-content">
            <div class="nav-icon simulation-icon">🎮</div>
            <div class="nav-info">
              <h3>情景模拟</h3>
              <p>进行模拟训练</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/logs')">
          <div class="nav-card-content">
            <div class="nav-icon logs-icon">📋</div>
            <div class="nav-info">
              <h3>服务日志</h3>
              <p>记录服务活动信息</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/growth-track')">
          <div class="nav-card-content">
            <div class="nav-icon growth-icon">📈</div>
            <div class="nav-info">
              <h3>成长轨迹</h3>
              <p>跟踪儿童成长数据</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="8">
        <div class="nav-card" @click="navigateTo('/profile')">
          <div class="nav-card-content">
            <div class="nav-icon profile-icon">👤</div>
            <div class="nav-info">
              <h3>个人中心</h3>
              <p>管理个人信息</p>
            </div>
            <div class="nav-arrow">→</div>
          </div>
        </div>
      </a-col>
    </a-row>

    <!-- 统计数据卡片 -->
    <div class="stats-section">
      <h2>工作统计</h2>
      <a-row :gutter="[24, 24]">
        <a-col :xs="12" :sm="6" :md="6">
          <div class="stat-card">
            <div class="stat-icon clock-icon">
              <ClockCircleOutlined />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ workStats.totalServiceLogs }}</div>
              <div class="stat-label">服务总次数</div>
            </div>
          </div>
        </a-col>
        <a-col :xs="12" :sm="6" :md="6">
          <div class="stat-card">
            <div class="stat-icon calendar-icon">
              <CalendarOutlined />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ workStats.totalServiceHours }}</div>
              <div class="stat-label">服务时长（小时）</div>
            </div>
          </div>
        </a-col>
        <a-col :xs="12" :sm="6" :md="6">
          <div class="stat-card">
            <div class="stat-icon user-icon">
              <UserOutlined />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ workStats.recentServiceCount }}</div>
              <div class="stat-label">最近服务次数</div>
            </div>
          </div>
        </a-col>
        <a-col :xs="12" :sm="6" :md="6">
          <div class="stat-card">
            <div class="stat-icon check-icon">
              <CheckCircleOutlined />
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ workStats.avgServiceHours.toFixed(1) }}</div>
              <div class="stat-label">平均服务时长（小时）</div>
            </div>
          </div>
        </a-col>
      </a-row>
    </div>

    <!-- 最近活动 -->
    <div class="recent-activities">
      <h2>最近活动</h2>
      <a-list
        :grid="{ gutter: 24, xs: 1, sm: 1, md: 2 }"
        :data-source="activities"
        :pagination="{ pageSize: 4, hideOnSinglePage: true }"
      >
        <template #renderItem="{ item }">
          <a-list-item>
            <div class="activity-card">
              <div class="activity-content">
                <div class="activity-icon" :class="item.type + '-icon'">
                  {{ item.icon }}
                </div>
                <div class="activity-info">
                  <h3>{{ item.title }}</h3>
                  <p>{{ item.description }}</p>
                  <div class="activity-time">{{ item.time }}</div>
                </div>
              </div>
            </div>
          </a-list-item>
        </template>
      </a-list>
    </div>

    <!-- 系统状态 -->
    <div class="system-status">
      <h2>系统状态</h2>
      <div class="status-card">
        <div class="status-content">
          <div class="status-item">
            <div class="status-icon">
              <CloudOutlined />
            </div>
            <div class="status-info">
              <div class="status-label">后端服务状态</div>
              <div class="status-value" :class="backendStatus ? 'online' : 'offline'">
                {{ backendStatus ? '在线' : '离线' }}
              </div>
            </div>
          </div>
          <div class="status-item">
            <div class="status-icon">
              <DatabaseOutlined />
            </div>
            <div class="status-info">
              <div class="status-label">数据库连接</div>
              <div class="status-value" :class="dbStatus ? 'online' : 'offline'">
                {{ dbStatus ? '正常' : '异常' }}
              </div>
            </div>
          </div>
          <div class="status-item">
            <div class="status-icon">
              <SettingOutlined />
            </div>
            <div class="status-info">
              <div class="status-label">系统版本</div>
              <div class="status-value">{{ systemVersion }}</div>
            </div>
          </div>
        </div>
        <div class="test-button">
          <a-button type="primary" @click="testApi" :loading="loading" class="primary-button">
            测试后端连接
          </a-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  ClockCircleOutlined,
  CalendarOutlined,
  UserOutlined,
  CheckCircleOutlined,
  DatabaseOutlined,
  CloudOutlined,
  FileTextOutlined,
  PlayCircleOutlined,
  SettingOutlined
} from '@ant-design/icons-vue'
import request from '../utils/request'
import api from '../api'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const backendStatus = ref(true)
const dbStatus = ref(true)
const systemVersion = ref('1.0.0')

// 工作统计数据
const workStats = ref({
  totalServiceLogs: 0,
  totalServiceHours: 0,
  avgServiceHours: 0,
  recentServiceCount: 0
})

// 最近活动数据
const activities = ref([])

// 获取工作统计和最近活动数据
const fetchWorkStatsAndActivities = async () => {
  try {
    console.log('开始获取工作统计和最近活动数据...')
    // 调用API获取成长轨迹数据，其中包含工作统计和最近活动
    // 注意：API响应拦截器已经返回response.data，所以这里直接得到数据对象
    const growthTrackData = await api.getGrowthTrack()
    
    console.log('API返回的成长轨迹数据:', growthTrackData)
    console.log('数据类型:', typeof growthTrackData)
    
    if (growthTrackData && typeof growthTrackData === 'object') {
      console.log('解析后的成长轨迹数据:', growthTrackData)
      
      // 更新工作统计数据
      workStats.value = {
        totalServiceLogs: growthTrackData.totalServiceLogs || 0,
        totalServiceHours: growthTrackData.totalServiceHours || 0,
        avgServiceHours: growthTrackData.avgServiceHours || 0,
        recentServiceCount: growthTrackData.recentServiceLogs ? growthTrackData.recentServiceLogs.length : 0
      }
      
      console.log('更新后的工作统计数据:', workStats.value)
      
      // 如果有最近服务日志，转换为活动数据
      if (growthTrackData.recentServiceLogs && Array.isArray(growthTrackData.recentServiceLogs)) {
        const recentLogs = growthTrackData.recentServiceLogs
        console.log('最近服务日志数量:', recentLogs.length)
        
        // 转换服务日志为活动数据格式
        activities.value = recentLogs.map((log, index) => {
          // 格式化时间
          const time = log.createTime ? new Date(log.createTime).toLocaleString() : ''
          
          return {
            id: log.id || index + 1,
            title: '服务记录',
            description: log.activities || '服务日志',
            time: time,
            icon: '📋',
            type: 'log'
          }
        })
        
        console.log('更新后的最近活动数据:', activities.value)
      } else {
        // 如果没有最近服务日志，使用空数组
        activities.value = []
        console.log('没有最近服务日志，活动数据为空')
      }
    } else {
      console.error('获取到的数据无效:', growthTrackData)
      // 使用默认数据
      workStats.value = {
        totalServiceLogs: 0,
        totalServiceHours: 0,
        avgServiceHours: 0,
        recentServiceCount: 0
      }
      activities.value = []
    }
  } catch (error) {
    console.error('获取工作统计和最近活动数据失败:', error)
    console.error('错误详情:', error.response?.data || error.message || error)
    // 如果API调用失败，使用默认数据
    workStats.value = {
      totalServiceLogs: 0,
      totalServiceHours: 0,
      avgServiceHours: 0,
      recentServiceCount: 0
    }
    activities.value = []
  }
}

// 导航到指定页面
const navigateTo = (path) => {
  router.push(path)
}

// 测试后端API连接
const testApi = async () => {
  loading.value = true
  
  try {
    // 调用后端的/hello接口
    const response = await request.get('/hello')
    message.success('前后端联调测试成功！')
    backendStatus.value = true
    dbStatus.value = true
  } catch (error) {
    message.error('前后端联调测试失败，请检查后端服务是否启动')
    console.error('API调用错误:', error)
    backendStatus.value = false
  } finally {
    loading.value = false
  }
}

// 页面加载时自动测试后端连接并获取工作统计和最近活动
onMounted(() => {
  testApi()
  fetchWorkStatsAndActivities()
})

// 监听路由变化，当从其他页面返回首页时重新获取工作统计和最近活动数据
watch(
  () => route.path,
  (newPath, oldPath) => {
    // 当路径是首页时，重新获取工作统计和最近活动数据
    // 无论之前是什么路径，只要现在是首页，就刷新数据
    if (newPath === '/') {
      fetchWorkStatsAndActivities()
    }
  },
  { immediate: true } // 立即执行一次，确保初始加载时也能获取数据
)
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0;
  animation: fadeIn 0.6s ease;
}

/* 页面标题 */
.page-header {
  text-align: center;
  margin-bottom: 60px;
  padding: 40px 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  border-radius: 20px;
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.page-header h1 {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  margin-bottom: 16px;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-header p {
  font-size: 18px;
  color: #666;
  margin: 0;
  font-weight: 400;
}

.header-divider {
  width: 80px;
  height: 3px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  margin: 24px auto 0;
  opacity: 0.8;
}

/* 快速导航 */
.quick-nav {
  margin-bottom: 60px;
}

.nav-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 24px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  overflow: hidden;
  position: relative;
}

.nav-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(102, 126, 234, 0.05), transparent);
  transition: left 0.6s ease;
}

.nav-card:hover::before {
  left: 100%;
}

.nav-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
}

.nav-card-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
}

.nav-icon {
  font-size: 52px;
  opacity: 0.9;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.archive-icon {
  color: #667eea;
}

.info-icon {
  color: #52c41a;
}

.simulation-icon {
  color: #faad14;
}

.logs-icon {
  color: #ff7875;
}

.growth-icon {
  color: #73d13d;
}

.profile-icon {
  color: #9254de;
}

.nav-card:hover .nav-icon {
  transform: scale(1.1) rotate(5deg);
}

.nav-info {
  flex: 1;
}

.nav-info h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0 0 8px 0;
  transition: color 0.3s ease;
}

.nav-card:hover .nav-info h3 {
  color: #667eea;
}

.nav-info p {
  font-size: 14px;
  color: #666;
  margin: 0;
  line-height: 1.5;
  opacity: 0.8;
}

.nav-arrow {
  font-size: 20px;
  color: #999;
  transition: all 0.3s ease;
  opacity: 0.6;
  flex-shrink: 0;
}

.nav-card:hover .nav-arrow {
  color: #667eea;
  opacity: 1;
  transform: translateX(5px);
}

/* 统计数据卡片 */
.stats-section {
  margin-bottom: 60px;
}

.stats-section h2,
.recent-activities h2,
.system-status h2 {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-bottom: 28px;
  letter-spacing: -0.5px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.stats-section h2::before,
.recent-activities h2::before,
.system-status h2::before {
  content: '';
  width: 6px;
  height: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 3px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 32px 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 15px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.clock-icon {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  color: #667eea;
}

.calendar-icon {
  background: linear-gradient(135deg, rgba(82, 196, 26, 0.1) 0%, rgba(64, 169, 25, 0.1) 100%);
  color: #52c41a;
}

.user-icon {
  background: linear-gradient(135deg, rgba(250, 173, 20, 0.1) 0%, rgba(230, 162, 60, 0.1) 100%);
  color: #faad14;
}

.check-icon {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.1) 0%, rgba(255, 105, 107, 0.1) 100%);
  color: #ff4d4f;
}

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin: 0;
  font-weight: 500;
  opacity: 0.8;
}

/* 最近活动 */
.recent-activities {
  margin-bottom: 60px;
}

.activity-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 28px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.activity-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  opacity: 0.6;
  transition: opacity 0.3s ease;
}

.activity-card:hover::before {
  opacity: 1;
}

.activity-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
}

.activity-content {
  display: flex;
  align-items: flex-start;
  gap: 20px;
}

.activity-icon {
  font-size: 40px;
  opacity: 0.8;
  flex-shrink: 0;
  margin-top: 2px;
  transition: all 0.3s ease;
}

.activity-card:hover .activity-icon {
  transform: scale(1.1);
}

.activity-info {
  flex: 1;
}

.activity-info h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px 0;
  transition: color 0.3s ease;
}

.activity-card:hover .activity-info h3 {
  color: #667eea;
}

.activity-info p {
  font-size: 14px;
  color: #666;
  margin: 0 0 16px 0;
  line-height: 1.6;
  opacity: 0.8;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.activity-time {
  font-size: 13px;
  color: #999;
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 400;
}

.activity-time::before {
  content: '⏰';
  font-size: 12px;
}

/* 系统状态 */
.system-status {
  margin-bottom: 40px;
}

.status-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 32px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.status-card:hover {
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
}

.status-content {
  display: flex;
  flex-wrap: wrap;
  gap: 40px;
  margin-bottom: 32px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
  min-width: 200px;
}

.status-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  flex-shrink: 0;
  transition: all 0.3s ease;
}

.status-item:hover .status-icon {
  transform: scale(1.1) rotate(5deg);
  background: rgba(102, 126, 234, 0.2);
}

.status-info {
  flex: 1;
}

.status-label {
  font-size: 14px;
  color: #666;
  margin: 0 0 6px 0;
  font-weight: 500;
  opacity: 0.8;
}

.status-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
  transition: all 0.3s ease;
}

.status-value.online {
  color: #52c41a;
}

.status-value.offline {
  color: #ff4d4f;
}

.test-button {
  display: flex;
  justify-content: flex-end;
  margin-top: 24px;
}

.primary-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 25px;
  padding: 12px 28px;
  font-size: 16px;
  font-weight: 500;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  text-align: center;
}

.primary-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.primary-button:active {
  transform: translateY(0);
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .home-container {
    padding: 0;
  }
  
  .page-header {
    padding: 30px 20px;
    margin-bottom: 40px;
  }
  
  .page-header h1 {
    font-size: 28px;
  }
  
  .page-header p {
    font-size: 16px;
  }
  
  .quick-nav,
  .stats-section,
  .recent-activities {
    margin-bottom: 40px;
  }
  
  .nav-card-content {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
  
  .nav-info h3 {
    font-size: 18px;
  }
  
  .stat-card {
    flex-direction: column;
    text-align: center;
    gap: 16px;
    padding: 24px;
  }
  
  .stat-value {
    font-size: 32px;
  }
  
  .activity-content {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }
  
  .status-content {
    gap: 30px;
  }
  
  .status-item {
    flex-direction: column;
    text-align: center;
    gap: 12px;
  }
  
  .test-button {
    justify-content: center;
  }
}
</style>