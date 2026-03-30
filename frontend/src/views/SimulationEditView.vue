<template>
  <div class="simulation-edit-view">
    <h2>{{ isEdit ? '编辑模拟场景' : '创建模拟场景' }}</h2>
    <a-card class="simulation-edit-card">
      <a-form layout="vertical" :model="formData" :rules="formRules" ref="formRef">
        <a-row :gutter="[16, 16]">
          <a-col :span="12">
            <a-form-item label="场景标题" name="title" required>
              <a-input v-model:value="formData.title" placeholder="请输入场景标题" />
            </a-form-item>
          </a-col>
          <a-col :span="12">
            <a-form-item label="场景类型" name="type" required>
              <a-select v-model:value="formData.type" placeholder="请选择场景类型">
                <a-select-option value="行为管理">行为管理</a-select-option>
                <a-select-option value="沟通技巧">沟通技巧</a-select-option>
                <a-select-option value="社交互动">社交互动</a-select-option>
                <a-select-option value="情绪调节">情绪调节</a-select-option>
                <a-select-option value="康复训练">康复训练</a-select-option>
                <a-select-option value="你好你好">你好你好</a-select-option>
              </a-select>
            </a-form-item>
          </a-col>
        </a-row>
        
        <a-form-item label="场景描述" name="description" required>
          <a-textarea v-model:value="formData.description" placeholder="请输入场景描述" rows="3" />
        </a-form-item>
        
        <a-form-item label="图片URL" name="imageUrl">
          <a-input v-model:value="formData.imageUrl" placeholder="请输入图片URL" />
        </a-form-item>
        
        <a-form-item label="正确答案索引" name="correctAnswer" required>
          <a-input-number v-model:value="formData.correctAnswer" :min="0" placeholder="请输入正确答案的索引（从0开始）" style="width: 100%" />
        </a-form-item>
        
        <a-form-item label="答案解析" name="explanation" required>
          <a-textarea v-model:value="formData.explanation" placeholder="请输入答案解析" rows="4" />
        </a-form-item>
        
        <a-form-item label="最佳实践" name="bestPractice" required>
          <a-textarea v-model:value="formData.bestPractice" placeholder="请输入最佳实践建议" rows="4" />
        </a-form-item>
        
        <a-form-item label="选项列表" required>
          <div v-for="(option, index) in formData.options" :key="index" class="option-item">
            <a-row :gutter="[16, 16]">
              <a-col :span="20">
                <a-input 
                  v-model:value="formData.options[index]" 
                  placeholder="请输入选项内容" 
                  :addon-before="`选项${index + 1}`" 
                />
              </a-col>
              <a-col :span="4">
                <a-button danger @click="removeOption(index)" :disabled="formData.options.length <= 2">
                  删除
                </a-button>
              </a-col>
            </a-row>
          </div>
          <a-button type="dashed" @click="addOption" block>
            <template #icon>
              <plus-outlined />
            </template>
            添加选项
          </a-button>
        </a-form-item>
        
        <div class="action-buttons">
          <a-button type="primary" @click="submitForm" :loading="isSubmitting">
            {{ isSubmitting ? '提交中...' : '提交' }}
          </a-button>
          <a-button @click="goBack">
            返回
          </a-button>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { PlusOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import api from '../api';

const route = useRoute();
const router = useRouter();
const formRef = ref(null);

// 表单数据
const formData = reactive({
  title: '',
  description: '',
  type: '',
  imageUrl: '',
  options: ['', '', ''], // 默认3个选项
  correctAnswer: 0,
  explanation: '',
  bestPractice: ''
});

// 表单验证规则
const formRules = reactive({
  title: [{ required: true, message: '请输入场景标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择场景类型', trigger: 'change' }],
  description: [{ required: true, message: '请输入场景描述', trigger: 'blur' }],
  correctAnswer: [
    { required: true, message: '请输入正确答案索引', trigger: 'blur' },
    { type: 'number', min: 0, message: '索引必须大于等于0', trigger: 'blur' }
  ],
  explanation: [{ required: true, message: '请输入答案解析', trigger: 'blur' }],
  bestPractice: [{ required: true, message: '请输入最佳实践', trigger: 'blur' }]
});

// 状态管理
const isSubmitting = ref(false);
const isEdit = computed(() => !!route.params.id);

const upsertScenarioToLocalStorage = (scenario) => {
  if (!scenario) return;
  const scenarioId = scenario.id ?? scenario.scenarioId ?? scenario.simulationId;
  if (!scenarioId) return;

  const storedScenarios = localStorage.getItem('simulationList') || '[]';
  const scenarios = JSON.parse(storedScenarios);
  const list = Array.isArray(scenarios) ? scenarios : [];
  const next = list.filter(item => String(item.id ?? item.scenarioId ?? item.simulationId) !== String(scenarioId));
  next.push({
    ...scenario,
    id: scenarioId
  });
  localStorage.setItem('simulationList', JSON.stringify(next));
};

const normalizeScenario = (raw) => {
  if (!raw || typeof raw !== 'object') {
    return null;
  }
  return {
    ...raw,
    id: raw.id ?? raw.scenarioId ?? raw.simulationId ?? null,
    options: Array.isArray(raw.options) ? raw.options : []
  };
};

// 添加选项
const addOption = () => {
  formData.options.push('');
};

// 删除选项
const removeOption = (index) => {
  if (formData.options.length > 2) {
    formData.options.splice(index, 1);
    // 如果删除的是当前选中的正确答案，调整正确答案索引
    if (formData.correctAnswer > index) {
      formData.correctAnswer--;
    } else if (formData.correctAnswer >= formData.options.length) {
      formData.correctAnswer = formData.options.length - 1;
    }
  }
};

// 获取场景详情（编辑时）
const fetchScenarioDetail = async () => {
  if (isEdit.value) {
    try {
      isSubmitting.value = true;
      const response = await api.getScenarioDetail(route.params.id);
      const scenario = normalizeScenario(response?.data ?? response);
      if (!scenario) {
        throw new Error('场景详情数据格式错误');
      }
      
      // 填充表单数据
      formData.title = scenario.title;
      formData.description = scenario.description;
      formData.type = scenario.type;
      formData.imageUrl = scenario.imageUrl;
      formData.options = scenario.options || ['', '', ''];
      formData.correctAnswer = scenario.correctAnswer;
      formData.explanation = scenario.explanation;
      formData.bestPractice = scenario.bestPractice;
    } catch (error) {
      console.error('获取场景详情失败:', error);
      message.error('获取场景详情失败');
      router.push('/simulation');
    } finally {
      isSubmitting.value = false;
    }
  }
};

// 提交表单
const submitForm = async () => {
  if (!formRef.value) return;
  
  try {
    // 验证表单
    await formRef.value.validate();
    
    // 过滤空选项
    const validOptions = formData.options.filter(option => option && option.trim() !== '');
    if (validOptions.length < 2) {
      message.error('至少需要2个有效的选项');
      return;
    }
    
    isSubmitting.value = true;
    
    // 准备提交数据
    const submitData = {
      ...formData,
      options: validOptions
    };
    
    console.log('提交的数据:', JSON.stringify(submitData, null, 2));
    
    let response;
    if (isEdit.value) {
      // 编辑场景
      try {
        response = await api.updateScenario(route.params.id, submitData);
        console.log('更新场景响应:', response);
        const updatedScenario = {
          ...submitData,
          ...(response?.data ?? response ?? {}),
          id: route.params.id,
          updateTime: new Date().toISOString()
        };
        upsertScenarioToLocalStorage(updatedScenario);
        message.success('场景更新成功');
      } catch (apiError) {
        console.error('API更新场景失败，尝试本地更新:', apiError);
        const storedScenarios = localStorage.getItem('simulationList') || '[]';
        const scenarios = JSON.parse(storedScenarios);
        const updatedScenarios = Array.isArray(scenarios)
          ? scenarios.map(item => {
              const itemId = item.id ?? item.scenarioId ?? item.simulationId;
              if (String(itemId) === String(route.params.id)) {
                return {
                  ...item,
                  ...submitData,
                  id: itemId,
                  updateTime: new Date().toISOString()
                };
              }
              return item;
            })
          : [];
        localStorage.setItem('simulationList', JSON.stringify(updatedScenarios));
        message.success('场景更新成功（本地存储）');
      }
    } else {
      // 创建场景
      try {
        response = await api.createScenario(submitData);
        console.log('创建场景响应:', response);
        const createdFromApi = response?.data ?? response ?? {};
        const createdScenario = {
          ...submitData,
          ...createdFromApi,
          id: createdFromApi.id ?? createdFromApi.scenarioId ?? createdFromApi.simulationId ?? Date.now(),
          createTime: createdFromApi.createTime || new Date().toISOString(),
          updateTime: createdFromApi.updateTime || new Date().toISOString()
        };
        upsertScenarioToLocalStorage(createdScenario);
        message.success('场景创建成功');
      } catch (apiError) {
        console.error('API创建场景失败，使用本地存储:', apiError);
        // 从localStorage获取现有场景
        const storedScenarios = localStorage.getItem('simulationList') || '[]';
        const scenarios = JSON.parse(storedScenarios);
        
        // 生成新的ID（使用当前时间戳）
        const newId = Date.now();
        
        // 创建新场景对象
        const newScenario = {
          ...submitData,
          id: newId,
          createTime: new Date().toISOString(),
          updateTime: new Date().toISOString()
        };
        
        // 添加到场景列表
        scenarios.push(newScenario);
        
        // 保存到localStorage
        localStorage.setItem('simulationList', JSON.stringify(scenarios));
        message.success('场景创建成功（本地存储）');
      }
    }
    
    // 跳转到场景列表页
    router.push('/simulation');
  } catch (error) {
    console.error('提交表单失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    console.error('请求URL:', error.config?.url);
    console.error('请求数据:', error.config?.data);
    message.error(isEdit.value ? '场景更新失败' : '场景创建失败');
  } finally {
    isSubmitting.value = false;
  }
};

// 返回列表
const goBack = () => {
  router.push('/simulation');
};

// 页面加载时获取数据
onMounted(() => {
  fetchScenarioDetail();
});
</script>

<style scoped>
.simulation-edit-view {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.simulation-edit-card {
  margin-top: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.option-item {
  margin-bottom: 12px;
}

.action-buttons {
  margin-top: 24px;
  display: flex;
  gap: 16px;
  justify-content: flex-start;
}
</style>
