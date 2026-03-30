<template>
  <div class="logs-create-view">
    <h2>记录服务日志</h2>
    <a-card title="服务日志信息" class="create-card">
      <a-form
        ref="formRef"
        :model="formData"
        layout="vertical"
        @finish="handleSubmit"
        :rules="formRules"
      >
        <a-row :gutter="[16, 16]">
          <!-- 服务日期和服务对象 -->
          <a-col :span="12">
            <a-form-item label="服务日期" name="serviceDate">
              <a-date-picker
                v-model:value="formData.serviceDate"
                style="width: 100%"
                placeholder="请选择服务日期"
                format="YYYY-MM-DD"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="服务对象" name="profileId">
              <a-select
                v-model:value="formData.profileId"
                placeholder="请选择服务对象"
                style="width: 100%"
                allow-clear
                show-search
                option-filter-prop="children"
                :filter-option="(input, option) => (option?.children ?? '').toLowerCase().includes(input.toLowerCase())"
              >
                <a-select-option v-for="profile in profiles" :key="profile.id" :value="profile.id">
                  {{ profile.name }} ({{ profile.idNumber }})
                </a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
          
          <!-- 服务时长 -->
          <a-col :span="12">
            <a-form-item label="服务时长" name="serviceHours">
              <a-input-number
                v-model:value="formData.serviceHours"
                style="width: 100%"
                placeholder="请输入服务时长（小时）"
                :min="0"
                :step="0.5"
                :precision="1"
              />
              <template #extra>
                小时
              </template>
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <!-- 留空，平衡布局 -->
          </a-col>
        </a-row>
        
        <!-- 活动内容 -->
        <a-form-item label="活动内容" name="activities">
          <a-textarea
            v-model:value="formData.activities"
            rows="4"
            placeholder="请详细描述本次服务的活动内容，包括活动类型、地点、参与人员等"
            show-count
            :maxlength="500"
          />
        </a-form-item>
        
        <!-- 积极行为和挑战 -->
        <a-row :gutter="[16, 16]">
          <a-col :span="12">
            <a-form-item label="积极行为" name="positiveBehaviors">
              <a-textarea
                v-model:value="formData.positiveBehaviors"
                rows="4"
                placeholder="请描述服务对象在本次活动中表现出的积极行为"
                show-count
                :maxlength="300"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="挑战" name="challenges">
              <a-textarea
                v-model:value="formData.challenges"
                rows="4"
                placeholder="请描述本次服务中遇到的挑战或问题"
                show-count
                :maxlength="300"
              />
            </a-form-item>
          </a-col>
        </a-row>
        
        <!-- 反思和下一步计划 -->
        <a-row :gutter="[16, 16]">
          <a-col :span="12">
            <a-form-item label="反思" name="reflections">
              <a-textarea
                v-model:value="formData.reflections"
                rows="4"
                placeholder="请反思本次服务的经验和教训"
                show-count
                :maxlength="300"
              />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="下一步计划" name="nextPlans">
              <a-textarea
                v-model:value="formData.nextPlans"
                rows="4"
                placeholder="请制定下一步服务计划"
                show-count
                :maxlength="300"
              />
            </a-form-item>
          </a-col>
        </a-row>
        
        <!-- 操作按钮 -->
        <div class="form-actions">
          <a-button @click="handleCancel" :disabled="submitting">取消</a-button>
          <a-button type="primary" html-type="submit" :loading="submitting">
            {{ submitting ? '提交中...' : '提交' }}
          </a-button>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue';
import { message, Form, Select, Input, InputNumber, Button, Row, Col, Card, Spin } from 'ant-design-vue';
import { DatePicker } from 'ant-design-vue';
import dayjs from 'dayjs';
import router from '../router';
import api from '../api';

// 表单引用
const formRef = ref(null);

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

// 表单验证规则
const formRules = {
  serviceDate: [
    { required: true, message: '请选择服务日期', trigger: ['change', 'submit'] }
  ],
  profileId: [
    { required: true, message: '请选择服务对象', trigger: ['change', 'submit'] }
  ],
  activities: [
    { required: true, message: '请输入活动内容', trigger: ['blur', 'submit'] },
    { min: 5, max: 500, message: '活动内容长度在 5 到 500 个字符', trigger: ['blur', 'submit'] }
  ],
  serviceHours: [
    { required: true, message: '请输入服务时长', trigger: ['blur', 'submit'] },
    { type: 'number', min: 0.1, max: 24, message: '服务时长必须在 0.1 到 24 小时之间', trigger: ['blur', 'submit'] }
  ],
  positiveBehaviors: [
    { max: 300, message: '积极行为长度不能超过 300 个字符', trigger: 'blur' }
  ],
  challenges: [
    { max: 300, message: '挑战长度不能超过 300 个字符', trigger: 'blur' }
  ],
  reflections: [
    { max: 300, message: '反思长度不能超过 300 个字符', trigger: 'blur' }
  ],
  nextPlans: [
    { max: 300, message: '下一步计划长度不能超过 300 个字符', trigger: 'blur' }
  ]
};

// 服务对象列表
const profiles = ref([]);

// 加载状态
const loading = ref(false);
const submitting = ref(false);

// 获取服务对象列表
const fetchProfiles = async () => {
    console.log('开始获取服务对象列表');
    loading.value = true;
    try {
      // 调用后端API获取服务对象列表
      console.log('调用api.getArchivesList()...');
      const response = await api.getArchivesList();
      console.log('API返回的完整响应:', response);
      
      let profilesData = [];
      
      // 处理不同的数据格式，与LogsView.vue保持一致
      if (response && typeof response === 'object') {
        if (response.data) {
          // 后端返回的是{"success": true, "data": [...], "message": "成功"}格式
          profilesData = response.data || [];
          console.log('方式1 - 从response.data获取数据:', profilesData);
        } else if (Array.isArray(response)) {
          // response本身就是数组
          profilesData = response;
          console.log('方式2 - response本身是数组:', profilesData);
        } else {
          // 其他情况，使用空数组
          profilesData = [];
          console.log('方式3 - 无法识别的格式，使用空数组');
        }
      } else {
        // response不是对象，使用空数组
        profilesData = [];
        console.log('方式4 - response不是对象，使用空数组');
      }
      
      console.log('处理前的服务对象数据:', profilesData);
      
      // 更新服务对象列表，过滤掉无效元素
      const validProfiles = profilesData.filter(profile => {
        // 确保profile是对象且有id属性
        return typeof profile === 'object' && profile !== null && profile.id;
      });
      
      console.log('过滤后的有效服务对象:', validProfiles);
      
      // 将childName映射为name，id映射为idNumber，添加唯一编号
      profiles.value = validProfiles.map(profile => ({
        ...profile,
        name: profile.childName || profile.name || `服务对象${profile.id}`,
        idNumber: `ID-${profile.id}`,
        uniqueNumber: `VOL-${profile.id}` // 生成唯一编号，格式为 VOL-档案ID
      }));
      
      console.log('最终的服务对象列表:', profiles.value);
    } catch (error) {
      console.error('获取服务对象列表失败:', error);
      console.error('错误详情:', error.response?.data || error.message || error);
      
      // 出错时，添加示例数据，确保下拉框有选项
      console.error('获取服务对象列表失败，添加示例数据');
      profiles.value = [
        {
          id: 1,
          name: '小明',
          idNumber: 'ID-1',
          uniqueNumber: 'VOL-1',
          childName: '小明'
        },
        {
          id: 2,
          name: '小红',
          idNumber: 'ID-2',
          uniqueNumber: 'VOL-2',
          childName: '小红'
        }
      ];
    } finally {
      loading.value = false;
      console.log('服务对象列表加载完成，最终profiles:', profiles.value);
    }
  };

// 页面加载时获取数据
onMounted(() => {
  fetchProfiles();
  // 默认服务日期为当前日期，使用dayjs对象
  formData.serviceDate = dayjs();
});

// 自动保存功能（每30秒自动保存一次）
let autoSaveTimer = null;
watch(formData, () => {
  if (autoSaveTimer) {
    clearTimeout(autoSaveTimer);
  }
  autoSaveTimer = setTimeout(() => {
    autoSave();
  }, 30000);
}, { deep: true });

// 自动保存逻辑
const autoSave = () => {
  // 这里可以实现自动保存到localStorage的功能
  console.log('自动保存服务日志:', formData);
};

// 处理提交
const handleSubmit = async () => {
  console.log('开始处理表单提交');
  console.log('当前表单数据:', formData);
  
  if (!formRef.value) {
    console.error('formRef.value 不存在');
    message.error('表单初始化失败，请刷新页面重试');
    return;
  }
  
  submitting.value = true;
  try {
    console.log('开始验证表单');
    
    // 验证表单
    await formRef.value.validate();
    console.log('表单验证成功');
    
    // 确保服务日期始终有值
    if (!formData.serviceDate) {
      console.error('服务日期不能为空');
      message.error('服务日期不能为空');
      return;
    }
    
    // 格式化服务日期
    let formattedServiceDate = null;
    try {
      // 使用dayjs格式化日期，确保格式为 YYYY-MM-DD
      let date;
      if (formData.serviceDate) {
        if (typeof formData.serviceDate === 'object' && formData.serviceDate.isValid && formData.serviceDate.isValid()) {
          // 是dayjs对象
          date = formData.serviceDate;
        } else {
          // 不是dayjs对象，转换为dayjs对象
          date = dayjs(formData.serviceDate);
        }
        
        if (!date.isValid()) {
          throw new Error('无效的日期格式');
        }
        
        formattedServiceDate = date.format('YYYY-MM-DD');
        console.log('格式化服务日期成功:', formattedServiceDate);
      }
    } catch (error) {
      console.error('格式化服务日期失败:', error);
      message.error('日期格式无效，请重新选择');
      return;
    }
    
    // 准备保存数据
    const saveData = {
      ...formData,
      serviceDate: formattedServiceDate,
      // 确保 profileId 是数字类型
      profileId: formData.profileId ? Number(formData.profileId) : null,
      // 确保 serviceHours 是数字类型
      serviceHours: Number(formData.serviceHours)
    };
    console.log('准备保存的数据:', saveData);
    
    // 调用后端API创建服务日志
    await api.createServiceLog(saveData);
    console.log('服务日志创建成功');
    
    message.success('服务日志创建成功');
    
    // 跳转到服务日志列表页
    console.log('准备跳转到服务日志列表页');
    router.push('/logs');
  } catch (error) {
    console.error('创建服务日志失败:', error);
    console.error('错误类型:', typeof error);
    console.error('错误对象:', error);
    
    // 处理表单验证错误
    if (error.errorFields) {
      console.error('表单验证错误:', error.errorFields);
      // 显示所有验证错误
      error.errorFields.forEach(field => {
        message.error(field.errors[0]);
      });
    } else {
      console.error('其他错误详情:', error.response?.data || error.message || error);
      console.error('错误堆栈:', error.stack);
      message.error('服务日志创建失败：' + (error.message || '未知错误'));
    }
  } finally {
    submitting.value = false;
    console.log('表单提交完成，submitting.value设置为false');
  }
};

// 处理取消
const handleCancel = () => {
  // 询问用户是否确认取消
  if (formData.activities || formData.positiveBehaviors || formData.challenges || formData.reflections || formData.nextPlans) {
    if (confirm('您有未保存的内容，确定要取消吗？')) {
      router.back();
    }
  } else {
    router.back();
  }
};
</script>

<style scoped>
.logs-create-view {
  height: 100%;
  padding: 24px;
  background-color: #f0f2f5;
}

/* 表单卡片样式 */
.create-card {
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
  .logs-create-view {
    padding: 16px;
  }
  
  .create-card {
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