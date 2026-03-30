<template>
  <div class="logs-detail-view">
    <h2>服务日志详情</h2>
    
    <!-- 加载状态 -->
    <a-spin :spinning="loading">
      <!-- 日志卡片 -->
      <a-card title="日志基本信息" class="detail-card">
        <!-- 基本信息 -->
        <a-descriptions :column="2" bordered>
          <a-descriptions-item label="日志ID" span="2">{{ logDetail.id }}</a-descriptions-item>
          <a-descriptions-item label="服务日期">{{ formattedServiceDate }}</a-descriptions-item>
          <a-descriptions-item label="服务时长">{{ logDetail.serviceHours }} 小时</a-descriptions-item>
          <a-descriptions-item label="服务对象" span="2">{{ serviceObjectName }}</a-descriptions-item>
          <a-descriptions-item label="记录时间">{{ formattedCreateTime }}</a-descriptions-item>
          <a-descriptions-item label="更新时间">{{ formattedUpdateTime || '-' }}</a-descriptions-item>
        </a-descriptions>
      </a-card>
      
      <!-- 活动内容 -->
      <a-card title="活动内容" class="detail-card">
        <div class="content-section">
          <p class="content-text">{{ logDetail.activities || '-' }}</p>
        </div>
      </a-card>
      
      <!-- 服务反馈 -->
      <a-row :gutter="[16, 16]">
        <a-col :span="12">
          <a-card title="积极行为" class="detail-card feedback-card">
            <div class="content-section">
              <p class="content-text">{{ logDetail.positiveBehaviors || '-' }}</p>
            </div>
          </a-card>
        </a-col>
        <a-col :span="12">
          <a-card title="挑战" class="detail-card feedback-card">
            <div class="content-section">
              <p class="content-text">{{ logDetail.challenges || '-' }}</p>
            </div>
          </a-card>
        </a-col>
      </a-row>
      
      <!-- 反思与计划 -->
      <a-row :gutter="[16, 16]">
        <a-col :span="12">
          <a-card title="反思" class="detail-card feedback-card">
            <div class="content-section">
              <p class="content-text">{{ logDetail.reflections || '-' }}</p>
            </div>
          </a-card>
        </a-col>
        <a-col :span="12">
          <a-card title="下一步计划" class="detail-card feedback-card">
            <div class="content-section">
              <p class="content-text">{{ logDetail.nextPlans || '-' }}</p>
            </div>
          </a-card>
        </a-col>
      </a-row>
      
      <!-- 操作按钮 -->
      <div class="card-actions">
        <a-button type="primary" @click="handleEdit">
          <edit-outlined /> 编辑
        </a-button>
        <a-button danger @click="handleDelete">
          <delete-outlined /> 删除
        </a-button>
        <a-button @click="handleBack">
          <arrow-left-outlined /> 返回
        </a-button>
      </div>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { message, Modal } from 'ant-design-vue';
import { EditOutlined, DeleteOutlined, ArrowLeftOutlined } from '@ant-design/icons-vue';
import { useRoute, useRouter } from 'vue-router';
import api from '../api';

// 获取路由参数
const route = useRoute();
const router = useRouter();
const logId = route.params.id;

// 日志详情
const logDetail = ref({
  id: '',
  serviceDate: '',
  profileId: '',
  profileName: '',
  activities: '',
  positiveBehaviors: '',
  challenges: '',
  reflections: '',
  nextPlans: '',
  serviceHours: 0,
  createTime: '',
  updateTime: ''
});

// 加载状态
const loading = ref(true);

// 服务对象列表
const profiles = ref([]);

// 获取服务对象列表
const fetchProfiles = async () => {
  try {
    // 调用后端API获取服务对象列表
    const response = await api.getArchivesList();
    let profilesData = [];
    
    if (response && typeof response === 'object') {
      if (response.data) {
        profilesData = response.data || [];
      } else if (Array.isArray(response)) {
        profilesData = response;
      }
    }
    
    // 处理数据，添加唯一编号
    profiles.value = profilesData.map(profile => ({
      ...profile,
      uniqueNumber: `VOL-${profile.id}`
    }));
  } catch (error) {
    console.error('获取服务对象列表失败:', error);
  }
};

// 服务对象名称，包含唯一编号
const serviceObjectName = computed(() => {
  if (!logDetail.value.profileId) return '-';
  
  // 查找对应的服务对象
  const profile = profiles.value.find(p => Number(p.id) === Number(logDetail.value.profileId));
  
  if (profile) {
    return `${logDetail.value.profileName || profile.childName || profile.name} (${profile.uniqueNumber || `VOL-${profile.id}`})`;
  }
  
  return `${logDetail.value.profileName || `服务对象${logDetail.value.profileId}`} (VOL-${logDetail.value.profileId})`;
});

// 格式化服务日期
const formattedServiceDate = computed(() => {
  if (!logDetail.value.serviceDate) return '-';
  const date = new Date(logDetail.value.serviceDate);
  return isNaN(date.getTime()) ? logDetail.value.serviceDate : date.toLocaleString();
});

// 格式化创建时间
const formattedCreateTime = computed(() => {
  if (!logDetail.value.createTime) return '-';
  const date = new Date(logDetail.value.createTime);
  return isNaN(date.getTime()) ? logDetail.value.createTime : date.toLocaleString();
});

// 格式化更新时间
const formattedUpdateTime = computed(() => {
  if (!logDetail.value.updateTime) return '-';
  const date = new Date(logDetail.value.updateTime);
  return isNaN(date.getTime()) ? logDetail.value.updateTime : date.toLocaleString();
});

// 获取日志详情
const fetchLogDetail = async () => {
  loading.value = true;
  try {
    // 调用后端API获取服务日志详情
    const response = await api.getServiceLogDetail(logId);
    console.log('从API获取服务日志详情成功:', response);
    
    // 更新日志详情
    logDetail.value = {
      id: response.id || '',
      serviceDate: response.serviceDate || '',
      profileId: response.profileId || '',
      profileName: response.profileName || '',
      activities: response.activities || '',
      positiveBehaviors: response.positiveBehaviors || '',
      challenges: response.challenges || '',
      reflections: response.reflections || '',
      nextPlans: response.nextPlans || '',
      serviceHours: response.serviceHours || 0,
      createTime: response.createTime || '',
      updateTime: response.updateTime || ''
    };
  } catch (error) {
    console.error('获取服务日志详情失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    message.error('未找到该服务日志');
  } finally {
    loading.value = false;
  }
};

// 页面加载时获取数据
onMounted(async () => {
  // 并行获取日志详情和服务对象列表
  await Promise.all([
    fetchLogDetail(),
    fetchProfiles()
  ]);
});

// 处理编辑
const handleEdit = () => {
  router.push(`/logs/edit/${logId}`);
};

// 处理删除
const handleDelete = () => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除ID为${logId}的服务日志吗？`,
    okText: '确认',
    okType: 'danger',
    cancelText: '取消',
    onOk: async () => {
      loading.value = true;
      try {
        // 调用后端API删除服务日志
        await api.deleteServiceLog(logId);
        
        message.success('服务日志删除成功');
        router.push('/logs');
      } catch (error) {
        console.error('删除服务日志失败:', error);
        console.error('错误详情:', error.response?.data || error.message || error);
        message.error('删除服务日志失败：' + (error.message || '未知错误'));
      } finally {
        loading.value = false;
      }
    }
  });
};

// 处理返回
const handleBack = () => {
  router.back();
};
</script>

<style scoped>
.logs-detail-view {
  height: 100%;
  padding: 24px;
  background-color: #f0f2f5;
}

/* 卡片样式 */
.detail-card {
  margin-bottom: 16px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
}

/* 反馈卡片样式 */
.feedback-card {
  height: 100%;
  min-height: 200px;
}

/* 内容区域样式 */
.content-section {
  padding: 8px 0;
}

.content-text {
  line-height: 1.6;
  color: #333;
  white-space: pre-wrap;
  word-break: break-word;
}

/* 操作按钮样式 */
.card-actions {
  margin-top: 24px;
  display: flex;
  gap: 16px;
  justify-content: flex-start;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #f0f0f0;
}

.card-actions .ant-btn {
  border-radius: 6px;
  padding: 6px 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.card-actions .ant-btn-primary {
  background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.3);
}

.card-actions .ant-btn-primary:hover {
  background: linear-gradient(135deg, #40a9ff 0%, #69c0ff 100%);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.4);
  transform: translateY(-1px);
}

.card-actions .ant-btn-danger {
  background-color: #ff4d4f !important;
  border-color: #ff4d4f !important;
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.3);
}

.card-actions .ant-btn-danger:hover {
  background-color: #ff7875 !important;
  border-color: #ff7875 !important;
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4);
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-actions {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .card-actions .ant-btn {
    margin-bottom: 8px;
    width: 100%;
    max-width: 180px;
  }
}

/* 描述列表样式 */
:deep(.ant-descriptions-item-label) {
  font-weight: bold;
  background-color: #fafafa;
}

:deep(.ant-descriptions-item-content) {
  word-break: break-word;
}

:deep(.ant-spin-container) {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .logs-detail-view {
    padding: 16px;
  }
  
  :deep(.ant-descriptions) {
    :deep(.ant-descriptions-item) {
      :deep(.ant-descriptions-item-label) {
        display: block;
        margin-bottom: 8px;
      }
    }
  }
  
  :deep(.ant-row) {
    flex-direction: column;
  }
  
  :deep(.ant-col) {
    margin-bottom: 16px;
  }
  
  .card-actions {
    flex-direction: column;
  }
  
  .card-actions button {
    width: 100%;
  }
}
</style>