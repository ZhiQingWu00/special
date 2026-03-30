<template>
  <div class="growth-track-view">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>个人成长轨迹</h1>
      <div class="header-divider"></div>
    </div>
    
    <!-- 统计卡片 -->
    <a-row :gutter="[24, 24]" class="stats-row">
      <a-col :xs="24" :sm="12" :md="6">
        <div class="stat-card" :class="'stat-card-1'">
          <div class="stat-content">
            <div class="stat-title">总服务次数</div>
            <div class="stat-value">{{ growthTrackData.totalServiceLogs }}</div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="6">
        <div class="stat-card" :class="'stat-card-2'">
          <div class="stat-content">
            <div class="stat-title">总服务时长</div>
            <div class="stat-value">{{ growthTrackData.totalServiceHours }}<span class="stat-unit">小时</span></div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="6">
        <div class="stat-card" :class="'stat-card-3'">
          <div class="stat-content">
            <div class="stat-title">平均服务时长</div>
            <div class="stat-value">{{ growthTrackData.avgServiceHours.toFixed(2) }}<span class="stat-unit">小时</span></div>
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :sm="12" :md="6">
        <div class="stat-card" :class="'stat-card-4'">
          <div class="stat-content">
            <div class="stat-title">最近服务</div>
            <div class="stat-value">{{ recentServiceLogs.length }}<span class="stat-unit">次</span></div>
          </div>
        </div>
      </a-col>
    </a-row>
    
    <!-- 图表区域 -->
    <a-row :gutter="[24, 24]" class="charts-row">
      <a-col :xs="24" :md="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>每日服务次数趋势</h3>
          </div>
          <div class="chart-container">
            <a-table
              :columns="dailyCountColumns"
              :data-source="dailyCountRows"
              :pagination="false"
              :row-key="(record) => record.date"
              class="trend-table"
            />
          </div>
        </div>
      </a-col>
      <a-col :xs="24" :md="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>每日服务时长趋势</h3>
          </div>
          <div class="chart-container">
            <a-table
              :columns="dailyHoursColumns"
              :data-source="dailyHoursRows"
              :pagination="false"
              :row-key="(record) => record.date"
              class="trend-table"
            />
          </div>
        </div>
      </a-col>
    </a-row>
    
    <!-- 最近服务记录 -->
    <div class="records-section">
      <div class="section-header">
        <h3>最近服务记录</h3>
      </div>
      <div class="records-table-container">
        <a-table
          :columns="columns"
          :data-source="recentServiceLogs"
          :pagination="false"
          :row-key="(record) => record.id"
          class="records-table"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'action'">
              <a-button type="link" @click="handleView(record)" class="view-button">
                查看详情
              </a-button>
            </template>
          </template>
        </a-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { Statistic, Card, Row, Col, Table, Button, message } from 'ant-design-vue';
import router from '../router';
import api from '../api';

// 成长轨迹数据
const growthTrackData = ref({
  totalServiceLogs: 0,
  totalServiceHours: 0,
  avgServiceHours: 0.0,
  dailyStats: {},
  recentServiceLogs: []
});

// 最近服务记录
const recentServiceLogs = ref([]);

const dailyCountRows = ref([]);
const dailyHoursRows = ref([]);

// 表格列配置
const columns = [
  {
    title: '服务日期',
    dataIndex: 'serviceDate',
    key: 'serviceDate',
    customRender: ({ text }) => {
      if (!text) return '-';
      const date = new Date(text);
      return isNaN(date.getTime()) ? text : date.toLocaleDateString();
    }
  },
  {
    title: '服务对象',
    dataIndex: 'profileName',
    key: 'profileName',
    ellipsis: {
      tooltip: true
    }
  },
  {
    title: '活动内容',
    dataIndex: 'activities',
    key: 'activities',
    ellipsis: {
      tooltip: true
    }
  },
  {
    title: '服务时长',
    dataIndex: 'serviceHours',
    key: 'serviceHours',
    customRender: ({ text }) => {
      return text ? `${text} 小时` : '0 小时';
    }
  },
  {
    title: '操作',
    key: 'action'
  }
];

const dailyCountColumns = [
  {
    title: '日期',
    dataIndex: 'date',
    key: 'date'
  },
  {
    title: '服务次数',
    dataIndex: 'value',
    key: 'value'
  }
];

const dailyHoursColumns = [
  {
    title: '日期',
    dataIndex: 'date',
    key: 'date'
  },
  {
    title: '服务时长(小时)',
    dataIndex: 'value',
    key: 'value'
  }
];

const normalizeDateKey = (value) => {
  if (!value) return '';
  const date = new Date(value);
  if (!isNaN(date.getTime())) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
  if (typeof value === 'string') {
    const trimmed = value.trim();
    return trimmed.split('T')[0].split(' ')[0];
  }
  return '';
};

const formatDateLabel = (dateKey) => {
  if (!dateKey) return '';
  const parts = dateKey.split('-');
  if (parts.length === 3) {
    return `${parts[1]}-${parts[2]}`;
  }
  return dateKey;
};

const buildDailyTrend = () => {
  const dailyMap = {};
  const dailyStats = growthTrackData.value.dailyStats || {};

  if (Object.keys(dailyStats).length > 0) {
    Object.keys(dailyStats).forEach((rawDate) => {
      const key = normalizeDateKey(rawDate);
      const stats = dailyStats[rawDate] || {};
      if (!key) return;
      dailyMap[key] = {
        count: Number(stats.count || 0),
        hours: Number(stats.hours || 0)
      };
    });
  } else if (recentServiceLogs.value.length > 0) {
    recentServiceLogs.value.forEach((log) => {
      const key = normalizeDateKey(log.serviceDate || log.createTime);
      if (!key) return;
      if (!dailyMap[key]) {
        dailyMap[key] = { count: 0, hours: 0 };
      }
      dailyMap[key].count += 1;
      dailyMap[key].hours += Number(log.serviceHours || 0);
    });
  }

  const sortedKeys = Object.keys(dailyMap).sort();
  if (sortedKeys.length === 0) {
    const labels = [];
    const counts = [];
    const hours = [];
    const today = new Date();
    for (let i = 6; i >= 0; i -= 1) {
      const date = new Date(today);
      date.setDate(today.getDate() - i);
      const key = normalizeDateKey(date);
      labels.push(key);
      counts.push(0);
      hours.push(0);
    }
    return { labels, counts, hours };
  }

  const first = new Date(sortedKeys[0]);
  const last = new Date(sortedKeys[sortedKeys.length - 1]);
  if (isNaN(first.getTime()) || isNaN(last.getTime())) {
    return {
      labels: sortedKeys,
      counts: sortedKeys.map((key) => dailyMap[key]?.count || 0),
      hours: sortedKeys.map((key) => dailyMap[key]?.hours || 0)
    };
  }

  const labels = [];
  const counts = [];
  const hours = [];
  const cursor = new Date(first);
  while (cursor <= last) {
    const key = normalizeDateKey(cursor);
    const stats = dailyMap[key] || { count: 0, hours: 0 };
    labels.push(key);
    counts.push(stats.count);
    hours.push(stats.hours);
    cursor.setDate(cursor.getDate() + 1);
  }

  return { labels, counts, hours };
};

// 更新图表数据
const updateChartData = () => {
  const { labels, counts, hours } = buildDailyTrend();

  dailyCountRows.value = labels.map((date, index) => ({
    date: formatDateLabel(date),
    value: counts[index]
  }));
  dailyHoursRows.value = labels.map((date, index) => ({
    date: formatDateLabel(date),
    value: hours[index]
  }));
};

// 获取成长轨迹数据
const fetchGrowthTrackData = async () => {
  try {
    const response = await api.getGrowthTrack();
    console.log('API返回的成长轨迹数据:', response);
    
    if (response && typeof response === 'object') {
      growthTrackData.value = {
        totalServiceLogs: response.totalServiceLogs || 0,
        totalServiceHours: response.totalServiceHours || 0,
        avgServiceHours: response.avgServiceHours || 0.0,
        dailyStats: response.dailyStats || {},
        recentServiceLogs: response.recentServiceLogs || []
      };
      
      recentServiceLogs.value = growthTrackData.value.recentServiceLogs;
      updateChartData();
    } else {
      console.warn('API返回的数据格式不符合预期:', response);
      message.error('获取成长轨迹数据失败：数据格式错误');
      updateChartData();
    }
  } catch (error) {
    console.error('获取成长轨迹数据失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    message.error('获取成长轨迹数据失败：' + (error.message || '未知错误'));
    updateChartData();
  }
};

// 处理查看详情
const handleView = (record) => {
  // 跳转到服务日志详情页
  router.push(`/logs/${record.id}`);
};

// 监听成长轨迹数据变化，更新图表
watch(
  () => growthTrackData.value,
  () => {
    updateChartData();
  },
  { deep: true }
);

// 页面加载时获取数据
onMounted(() => {
  updateChartData();
  fetchGrowthTrackData();
});
</script>

<style scoped>
.growth-track-view {
  width: 100%;
  animation: fadeIn 0.6s ease;
}

/* 页面标题 */
.page-header {
  margin-bottom: 40px;
  padding-bottom: 20px;
  position: relative;
}

.page-header h1 {
  font-size: 32px;
  font-weight: 600;
  color: #333;
  margin: 0;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-divider {
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  margin-top: 16px;
  opacity: 0.8;
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 32px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 28px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  overflow: hidden;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
}

/* 不同统计卡片的渐变背景 */
.stat-card-1 {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
}

.stat-card-2 {
  background: linear-gradient(135deg, rgba(82, 196, 26, 0.05) 0%, rgba(64, 169, 25, 0.05) 100%);
}

.stat-card-3 {
  background: linear-gradient(135deg, rgba(250, 173, 20, 0.05) 0%, rgba(230, 162, 60, 0.05) 100%);
}

.stat-card-4 {
  background: linear-gradient(135deg, rgba(255, 77, 79, 0.05) 0%, rgba(255, 105, 107, 0.05) 100%);
}

.stat-content {
  text-align: center;
  z-index: 1;
}

.stat-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
  font-weight: 500;
  opacity: 0.8;
}

.stat-value {
  font-size: 36px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

.stat-unit {
  font-size: 16px;
  color: #666;
  font-weight: 500;
  margin-left: 4px;
  background: none;
  -webkit-text-fill-color: inherit;
}

/* 图表区域 */
.charts-row {
  margin-bottom: 32px;
}

.chart-card {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  height: 400px;
  display: flex;
  flex-direction: column;
}

.chart-card:hover {
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
}

.chart-header {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.08);
}

.chart-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 10px;
}

.chart-header h3::before {
  content: '';
  width: 4px;
  height: 18px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.chart-container {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 最近服务记录 */
.records-section {
  margin-bottom: 0;
}

.section-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.08);
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-header h3::before {
  content: '';
  width: 4px;
  height: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
}

.records-table-container {
  background: rgba(255, 255, 255, 0.8);
  border: 1px solid rgba(102, 126, 234, 0.1);
  border-radius: 18px;
  padding: 24px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
}

.records-table-container:hover {
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.12);
  border-color: rgba(102, 126, 234, 0.3);
}

/* 表格样式 */
.records-table :deep(.ant-table) {
  background: transparent;
  border-radius: 12px;
  overflow: hidden;
}

.records-table :deep(.ant-table-thead > tr > th) {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.05) 0%, rgba(118, 75, 162, 0.05) 100%);
  font-weight: 600;
  padding: 16px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.2);
  font-size: 14px;
  color: #333;
}

.records-table :deep(.ant-table-thead > tr > th:first-child) {
  border-radius: 8px 0 0 8px;
}

.records-table :deep(.ant-table-thead > tr > th:last-child) {
  border-radius: 0 8px 8px 0;
}

.records-table :deep(.ant-table-tbody > tr) {
  transition: all 0.3s ease;
  border-bottom: 1px solid rgba(0, 0, 0, 0.06);
}

.records-table :deep(.ant-table-tbody > tr:hover) {
  background: rgba(102, 126, 234, 0.03);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.records-table :deep(.ant-table-tbody > tr > td) {
  padding: 16px;
  border-bottom: none;
  font-size: 14px;
  color: #666;
}

/* 查看详情按钮 */
.view-button {
  color: #667eea !important;
  font-weight: 500 !important;
  transition: all 0.3s ease !important;
  font-size: 14px !important;
  padding: 4px 12px !important;
  border-radius: 8px !important;
}

.view-button:hover {
  background: rgba(102, 126, 234, 0.1) !important;
  color: #764ba2 !important;
  transform: translateY(-1px) !important;
}

/* 图表配置 */
:deep(.chartjs-render-monitor) {
  width: 100% !important;
  height: 100% !important;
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

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header h1 {
    font-size: 24px;
  }
  
  .stat-card {
    padding: 20px;
  }
  
  .stat-value {
    font-size: 28px;
  }
  
  .stat-title {
    font-size: 13px;
  }
  
  .chart-card {
    height: 300px;
    padding: 16px;
  }
  
  .chart-container {
    padding: 12px;
  }
  
  .records-table-container {
    padding: 16px;
  }
  
  .section-header h3,
  .chart-header h3 {
    font-size: 16px;
  }
}
</style>