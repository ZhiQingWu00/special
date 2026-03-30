<template>
  <div class="archive-edit-view">
    <h2>{{ isEdit ? '编辑档案' : '添加档案' }}</h2>
    <a-card class="edit-card">
      <a-form
        :model="formData"
        :rules="rules"
        layout="vertical"
        ref="formRef"
      >
        <a-form-item label="儿童姓名" name="childName">
          <a-input v-model:value="formData.childName" placeholder="请输入儿童姓名" />
        </a-form-item>
        <a-form-item label="年龄" name="age">
          <a-input-number v-model:value="formData.age" :min="0" :max="100" placeholder="请输入年龄" />
        </a-form-item>
        <a-form-item label="残疾类型" name="disabilityType">
          <a-select v-model:value="formData.disabilityType" placeholder="请选择残疾类型">
            <a-select-option value="自闭症">自闭症</a-select-option>
            <a-select-option value="唐氏综合征">唐氏综合征</a-select-option>
            <a-select-option value="脑瘫">脑瘫</a-select-option>
            <a-select-option value="其他">其他</a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item
          v-if="formData.disabilityType === '其他'"
          label="请填写残疾类型"
          name="otherDisabilityType"
        >
          <a-input
            v-model:value="formData.otherDisabilityType"
            placeholder="请输入具体残疾类型"
            :maxlength="50"
          />
        </a-form-item>
        <a-form-item label="兴趣爱好" name="preferences">
          <a-textarea v-model:value="formData.preferences" rows="3" placeholder="请输入兴趣爱好" />
        </a-form-item>
        <a-form-item label="敏感点" name="sensitivePoints">
          <a-textarea v-model:value="formData.sensitivePoints" rows="3" placeholder="请输入敏感点" />
        </a-form-item>
        <a-form-item label="沟通方式" name="communicationMethods">
          <a-textarea v-model:value="formData.communicationMethods" rows="3" placeholder="请输入沟通方式" />
        </a-form-item>
        <a-form-item label="其他信息" name="otherInfo">
          <a-textarea v-model:value="formData.otherInfo" rows="3" placeholder="请输入其他信息" />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" @click="handleSubmit" :loading="loading">
            提交
          </a-button>
          <a-button style="margin-left: 8px" @click="handleCancel">
            取消
          </a-button>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { message } from 'ant-design-vue';
import api from '../api';

const router = useRouter();
const route = useRoute();
const formRef = ref(null);
const loading = ref(false);

// 表单数据
const formData = reactive({
  childName: '',
  age: null,
  disabilityType: '',
  otherDisabilityType: '',
  preferences: '',
  sensitivePoints: '',
  communicationMethods: '',
  otherInfo: ''
});

const presetDisabilityTypes = ['自闭症', '唐氏综合征', '脑瘫', '其他'];

// 表单规则
const rules = {
  childName: [
    { required: true, message: '请输入儿童姓名', trigger: 'blur' }
  ],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' },
    { type: 'number', message: '年龄必须是数字', trigger: 'blur' }
  ],
  disabilityType: [
    { required: true, message: '请选择残疾类型', trigger: 'change' }
  ],
  otherDisabilityType: [
    {
      validator: async (_rule, value) => {
        if (formData.disabilityType === '其他' && !String(value || '').trim()) {
          return Promise.reject('请输入具体残疾类型');
        }
        return Promise.resolve();
      },
      trigger: 'blur'
    }
  ]
};

// 是否为编辑模式
const isEdit = computed(() => {
  return !!route.params.id;
});

// 获取档案详情
const getArchiveDetail = async () => {
  try {
    // 获取并转换ID
    const id = Number(route.params.id);
    console.log('获取档案详情，原始ID：', route.params.id, '转换后ID：', id, '转换后类型：', typeof id);
    
    // 调用后端API获取档案详情
    const response = await api.getArchive(id);
    
    // 处理API响应
    let archive = null;
    if (response && typeof response === 'object') {
      if (response.success && response.data) {
        // 后端返回的是{"success": true, "data": {...}, "message": "成功"}格式
        archive = response.data;
      } else {
        // 其他情况，直接使用response
        archive = response;
      }
    }
    
    if (!archive) {
      console.error('未找到ID为', id, '的档案');
      message.error('未找到该档案，ID：' + id);
      // 重定向回档案列表页
      setTimeout(() => {
        router.push('/archives');
      }, 1500);
      return;
    }
    
    console.log('获取档案详情数据：', archive);
    
    // 填充表单数据，确保有默认值
    formData.childName = archive.childName || '';
    formData.age = archive.age || null;
    
    // 处理disabilityType：预设类型直接回显，非预设类型映射到“其他”并填充自定义文本
    let rawDisabilityType = '';
    if (Array.isArray(archive.disabilityType)) {
      rawDisabilityType = String(archive.disabilityType[0] || '').trim();
    } else if (typeof archive.disabilityType === 'string') {
      try {
        const parsed = JSON.parse(archive.disabilityType);
        if (Array.isArray(parsed)) {
          rawDisabilityType = String(parsed[0] || '').trim();
        } else {
          rawDisabilityType = archive.disabilityType.trim();
        }
      } catch (e) {
        rawDisabilityType = archive.disabilityType.trim();
      }
    } else if (archive.disabilityType != null) {
      rawDisabilityType = String(archive.disabilityType).trim();
    }

    if (!rawDisabilityType) {
      formData.disabilityType = '';
      formData.otherDisabilityType = '';
    } else if (presetDisabilityTypes.includes(rawDisabilityType)) {
      formData.disabilityType = rawDisabilityType;
      formData.otherDisabilityType = '';
    } else {
      formData.disabilityType = '其他';
      formData.otherDisabilityType = rawDisabilityType;
    }
    
    // 处理其他字段
    formData.preferences = archive.preferences || '';
    formData.sensitivePoints = archive.sensitivePoints || '';
    formData.communicationMethods = archive.communicationMethods || '';
    formData.otherInfo = archive.otherInfo || '';
    
    console.log('填充表单数据后的formData：', formData);
  } catch (error) {
    console.error('获取档案详情失败：', error);
    console.error('错误堆栈：', error.stack);
    message.error('获取档案详情失败：' + (error.message || '未知错误'));
    // 重定向回档案列表页
    setTimeout(() => {
      router.push('/archives');
    }, 1500);
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;
  try {
    await formRef.value.validate();
    loading.value = true;
    
    console.log('提交表单数据：', formData);
    
    // 准备保存数据
    const saveData = {
      ...formData,
      disabilityType: formData.disabilityType === '其他'
        ? String(formData.otherDisabilityType || '').trim()
        : formData.disabilityType
    };
    delete saveData.otherDisabilityType;
    
    if (isEdit.value) {
      // 更新档案
      const id = Number(route.params.id);
      console.log('开始更新档案，ID：', id);
      const response = await api.updateArchive(id, saveData);
      
      console.log('更新档案响应：', response);
      
      // 检查后端返回的状态
      if (response && response.success) {
        message.success('档案更新成功');
        router.push('/archives');
      } else {
        message.error('档案更新失败：' + (response.message || '未知错误'));
      }
    } else {
      // 创建档案
      console.log('开始创建档案');
      const response = await api.createArchive(saveData);
      
      console.log('创建档案响应：', response);
      
      // 检查后端返回的状态
      if (response && response.success) {
        message.success('档案创建成功');
        console.log('创建档案成功，跳转到档案列表页面');
        router.push('/archives');
      } else {
        message.error('档案创建失败：' + (response.message || '未知错误'));
      }
    }
  } catch (error) {
    console.error('提交表单失败：', error);
    if (error.errorFields) {
      // 表单验证失败
      console.error('表单验证失败：', error.errorFields);
    } else {
      message.error((isEdit.value ? '更新' : '创建') + '档案失败：' + (error.message || '未知错误'));
    }
  } finally {
    loading.value = false;
    console.log('表单提交完成，loading设置为false');
  }
};

// 取消操作
const handleCancel = () => {
  router.push('/archives');
};

watch(
  () => formData.disabilityType,
  (value) => {
    if (value !== '其他') {
      formData.otherDisabilityType = '';
    }
  }
);

// 页面挂载时，如果是编辑模式，获取档案详情
onMounted(() => {
  if (isEdit.value) {
    getArchiveDetail();
  }
});
</script>

<style scoped>
.archive-edit-view {
  height: 100%;
}

.edit-card {
  margin-top: 24px;
  max-width: 600px;
}
</style>