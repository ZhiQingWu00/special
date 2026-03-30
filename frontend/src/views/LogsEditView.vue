<template>
  <div class="logs-edit-view">
    <h2>编辑服务日志</h2>
    <a-card title="服务日志信息">
      <a-form :model="formData" layout="vertical" @finish="handleSubmit">
        <a-form-item label="服务日期" name="serviceDate" :rules="[{ required: true, message: '请选择服务日期', trigger: ['change', 'submit'] }]">
          <a-date-picker 
            v-model:value="formData.serviceDate" 
            style="width: 100%" 
            placeholder="请选择服务日期"
            format="YYYY-MM-DD"
          />
        </a-form-item>
        
        <a-form-item label="服务对象" name="profileId" :rules="[{ required: true, message: '请选择服务对象', trigger: ['change', 'submit'] }]">
          <a-select v-model:value="formData.profileId" placeholder="请选择服务对象" style="width: 100%">
            <a-select-option v-for="profile in profiles" :key="profile.id" :value="profile.id">
              {{ profile.name }} ({{ profile.idNumber }})
            </a-select-option>
          </a-select>
        </a-form-item>
        
        <a-form-item label="活动内容" name="activities" :rules="[{ required: true, message: '请输入活动内容', trigger: ['blur', 'submit'] }, { min: 5, max: 500, message: '活动内容长度在 5 到 500 个字符', trigger: ['blur', 'submit'] }]">
          <a-input-textarea v-model:value="formData.activities" rows="4" placeholder="请详细描述本次服务的活动内容，包括活动类型、地点、参与人员等" show-count :maxlength="500" />
        </a-form-item>
        
        <a-form-item label="积极行为" name="positiveBehaviors" :rules="[{ max: 300, message: '积极行为长度不能超过 300 个字符', trigger: 'blur' }]">
          <a-input-textarea v-model:value="formData.positiveBehaviors" rows="4" placeholder="请描述服务对象在本次活动中表现出的积极行为" show-count :maxlength="300" />
        </a-form-item>
        
        <a-form-item label="挑战" name="challenges" :rules="[{ max: 300, message: '挑战长度不能超过 300 个字符', trigger: 'blur' }]">
          <a-input-textarea v-model:value="formData.challenges" rows="4" placeholder="请描述本次服务中遇到的挑战或问题" show-count :maxlength="300" />
        </a-form-item>
        
        <a-form-item label="反思" name="reflections" :rules="[{ max: 300, message: '反思长度不能超过 300 个字符', trigger: 'blur' }]">
          <a-input-textarea v-model:value="formData.reflections" rows="4" placeholder="请反思本次服务的经验和教训" show-count :maxlength="300" />
        </a-form-item>
        
        <a-form-item label="下一步计划" name="nextPlans" :rules="[{ max: 300, message: '下一步计划长度不能超过 300 个字符', trigger: 'blur' }]">
          <a-input-textarea v-model:value="formData.nextPlans" rows="4" placeholder="请制定下一步服务计划" show-count :maxlength="300" />
        </a-form-item>
        
        <a-form-item label="服务时长" name="serviceHours" :rules="[{ required: true, message: '请输入服务时长', trigger: ['blur', 'submit'] }, { type: 'number', min: 0.1, max: 24, message: '服务时长必须在 0.1 到 24 小时之间', trigger: ['blur', 'submit'] }]">
          <a-input-number v-model:value="formData.serviceHours" style="width: 100%" placeholder="请输入服务时长（小时）" :min="0" :step="0.5" :precision="1" />
          <template #extra>
            小时
          </template>
        </a-form-item>
        
        <div class="form-actions">
          <a-button @click="handleCancel">取消</a-button>
          <a-button type="primary" html-type="submit" :loading="submitting">提交</a-button>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import { useRoute, useRouter } from 'vue-router';
import dayjs from 'dayjs';
import api from '../api';

// 获取路由参数
const route = useRoute();
const router = useRouter();
const logId = route.params.id;

// 表单数据
const formData = reactive({
  serviceDate: null,
  profileId: null,
  activities: '',
  positiveBehaviors: '',
  challenges: '',
  reflections: '',
  nextPlans: '',
  serviceHours: 1
});

// 服务对象列表
const profiles = ref([]);

// 提交状态
const submitting = ref(false);

// 获取服务对象列表
const fetchProfiles = async () => {
  console.log('开始获取服务对象列表');
  try {
    // 调用后端API获取服务对象列表
    const response = await api.getArchivesList();
    let profilesData = response.data || [];
    
    console.log('获取服务对象列表成功:', profilesData);
    
    // 更新服务对象列表，过滤掉无效元素
    profiles.value = profilesData.filter(profile => {
      // 确保profile是对象且有id和childName属性
      return typeof profile === 'object' && profile !== null && profile.id && profile.childName;
    });
    // 将childName映射为name，id映射为idNumber，确保与模板中使用的属性一致
    profiles.value = profiles.value.map(profile => ({
      ...profile,
      name: profile.childName,
      idNumber: `ID-${profile.id}`
    }));
    console.log('处理后的服务对象列表:', profiles.value);
  } catch (error) {
    console.error('获取服务对象列表失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    
    // 出错时，使用空数组
    profiles.value = [];
    // 只在控制台显示错误，不向用户显示，避免影响用户体验
    console.error('获取服务对象列表失败，已使用空数组');
  }
};

// 获取日志详情
const fetchLogDetail = async () => {
  try {
    // 调用后端API获取日志详情
    const logData = await api.getServiceLogDetail(logId);
    
    console.log('从后端API获取服务日志详情成功:', logData);
    
    // 更新表单数据
    formData.serviceDate = logData.serviceDate ? dayjs(logData.serviceDate) : null;
    formData.profileId = logData.profileId;
    formData.activities = logData.activities || '';
    formData.positiveBehaviors = logData.positiveBehaviors || '';
    formData.challenges = logData.challenges || '';
    formData.reflections = logData.reflections || '';
    formData.nextPlans = logData.nextPlans || '';
    formData.serviceHours = logData.serviceHours || 0;
    
    console.log('获取服务日志详情成功:', logData);
  } catch (error) {
    console.error('获取服务日志详情失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    message.error('获取服务日志详情失败：' + (error.message || '未知错误'));
  }
};

// 页面加载时获取数据
onMounted(() => {
  fetchProfiles();
  fetchLogDetail();
});

// 处理提交
const handleSubmit = async () => {
  submitting.value = true;
  try {
    // 格式化服务日期
    let formattedServiceDate = null;
    if (formData.serviceDate) {
      // 使用dayjs格式化日期，确保格式为 YYYY-MM-DD
      let date;
      if (typeof formData.serviceDate === 'object' && formData.serviceDate.isValid && formData.serviceDate.isValid()) {
        // 是dayjs对象
        date = formData.serviceDate;
      } else {
        // 不是dayjs对象，转换为dayjs对象
        date = dayjs(formData.serviceDate);
      }
      
      formattedServiceDate = date.format('YYYY-MM-DD');
    }
    
    // 准备更新数据
    const updateData = {
      ...formData,
      serviceDate: formattedServiceDate
    };
    
    // 调用后端API更新服务日志
    await api.updateServiceLog(logId, updateData);
    
    message.success('服务日志更新成功');
    router.push(`/logs/${logId}`);
  } catch (error) {
    console.error('服务日志更新失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    message.error('服务日志更新失败：' + (error.message || '未知错误'));
  } finally {
    submitting.value = false;
  }
};

// 处理取消
const handleCancel = () => {
  router.back();
};
</script>

<style scoped>
.logs-edit-view {
  height: 100%;
  padding: 24px;
  background-color: #f0f2f5;
}

/* 表单卡片样式 */
:deep(.ant-card) {
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.09);
  padding: 24px;
}

/* 表单样式优化 */
:deep(.ant-form-item) {
  margin-bottom: 16px;
}

:deep(.ant-input-textarea) {
  border-radius: 4px;
  resize: vertical;
}

:deep(.ant-input-number) {
  border-radius: 4px;
}

:deep(.ant-select) {
  border-radius: 4px;
}

:deep(.ant-picker) {
  border-radius: 4px;
}

/* 表单操作按钮样式 */
.form-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 16px;
  padding: 20px 0 0 0;
  border-top: 1px solid #f0f0f0;
}

.form-actions .ant-btn {
  border-radius: 6px;
  padding: 6px 18px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.form-actions .ant-btn-primary {
  background: linear-gradient(135deg, #1890ff 0%, #40a9ff 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(24, 144, 255, 0.3);
}

.form-actions .ant-btn-primary:hover {
  background: linear-gradient(135deg, #40a9ff 0%, #69c0ff 100%);
  box-shadow: 0 4px 12px rgba(24, 144, 255, 0.4);
  transform: translateY(-1px);
}

.form-actions .ant-btn-primary:disabled {
  background: #d9d9d9 !important;
  box-shadow: none !important;
  transform: none !important;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-actions {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .form-actions .ant-btn {
    width: 100%;
    max-width: 200px;
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .logs-edit-view {
    padding: 16px;
  }
  
  :deep(.ant-card) {
    padding: 16px;
  }
  
  :deep(.ant-row) {
    flex-direction: column;
  }
  
  :deep(.ant-col) {
    margin-bottom: 16px;
  }
}
</style>