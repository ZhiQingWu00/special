<template>
  <div class="archive-detail-view">
    <h2>档案详情</h2>
    
    <!-- 加载状态 -->
    <a-spin :spinning="loading">
      <!-- 档案卡片 -->
      <a-card title="基本信息" class="detail-card">
        <!-- 基本信息 -->
        <div class="info-row">
          <span class="label">儿童姓名：</span>
          <span class="value">{{ archive.childName || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="label">年龄：</span>
          <span class="value">{{ archive.age || '-' }}岁</span>
        </div>
        <div class="info-row">
          <span class="label">残疾类型：</span>
          <span class="value">{{ archive.disabilityType || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="label">兴趣爱好：</span>
          <span class="value">{{ archive.preferences || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="label">沟通方式：</span>
          <span class="value">{{ archive.communicationMethods || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="label">创建时间：</span>
          <span class="value">{{ archive.createTime || '-' }}</span>
        </div>
        <div class="info-row">
          <span class="label">最后更新：</span>
          <span class="value">{{ archive.updateTime || '-' }}</span>
        </div>
        <div class="action-buttons">
          <a-button type="primary" @click="handleEdit" :disabled="loading">编辑档案</a-button>
          <a-button danger style="margin-left: 8px" @click="handleDelete" :disabled="loading">删除档案</a-button>
          <a-button style="margin-left: 8px" @click="handleBack" :disabled="loading">返回列表</a-button>
        </div>
      </a-card>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { message, Modal } from 'ant-design-vue';

const router = useRouter();
const route = useRoute();

// 档案详情
const archive = ref({
  id: '',
  childName: '',
  age: '',
  disabilityType: '',
  preferences: '',
  communicationMethods: '',
  createTime: '',
  updateTime: ''
});

// 加载状态
const loading = ref(true);

// 格式化数组字段，移除引号和方括号
const formatArrayField = (value) => {
  if (!value) return '';
  
  let result = '';
  
  try {
    // 如果是字符串
    if (typeof value === 'string') {
      // 处理各种引号和方括号
      result = value
        .replace(/["'\[\]]/g, '') // 移除引号和方括号
        .replace(/\s+/g, '') // 移除所有空格
        .trim(); // 移除首尾空格
      
      // 如果有逗号分隔，转换为数组
      if (result.includes(',')) {
        result = result.split(',').join(', ');
      }
    } 
    // 如果是数组
    else if (Array.isArray(value)) {
      // 过滤空元素
      const filtered = value.filter(item => item && item.toString().trim() !== '');
      result = filtered.join(', ');
    } 
    // 其他类型
    else {
      result = value.toString();
    }
  } catch (error) {
    console.error('格式化数组字段失败:', error);
    result = value.toString();
  }
  
  return result;
};

// 格式化日期时间
const formatDateTime = (datetime) => {
  if (!datetime) return '';
  
  try {
    // 创建日期对象
    const date = new Date(datetime);
    
    // 检查日期是否有效
    if (isNaN(date.getTime())) {
      return datetime;
    }
    
    // 格式化日期时间
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    const seconds = String(date.getSeconds()).padStart(2, '0');
    
    // 返回格式化后的日期时间：YYYY-MM-DD HH:mm:ss
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  } catch (error) {
    console.error('格式化日期时间失败:', error);
    return datetime;
  }
};

// 获取档案详情
const getArchiveDetail = async () => {
  loading.value = true;
  try {
    // 打印完整的route对象，查看params.id的真实值
    console.log('完整的route对象:', route);
    
    // 获取并转换ID
    const id = Number(route.params.id);
    console.log('获取档案详情，原始ID：', route.params.id, '转换后ID：', id, '转换后类型：', typeof id);
    
    // 定义默认档案数据
    const defaultArchives = [
      {
        id: 1,
        childName: '张三',
        age: 8,
        gender: '男',
        disabilityType: ['自闭症'],
        preferences: ['绘画', '音乐'],
        communicationMethods: ['手势', '图片交流'],
        createTime: new Date().toISOString(),
        updateTime: new Date().toISOString()
      },
      {
        id: 2,
        childName: '李四',
        age: 6,
        gender: '女',
        disabilityType: ['唐氏综合征'],
        preferences: ['游戏', '户外活动'],
        communicationMethods: ['语言', '表情'],
        createTime: new Date().toISOString(),
        updateTime: new Date().toISOString()
      },
      {
        id: 3,
        childName: '王五',
        age: 10,
        gender: '男',
        disabilityType: ['脑瘫'],
        preferences: ['阅读', '拼图'],
        communicationMethods: ['辅助沟通设备', '手势'],
        createTime: new Date().toISOString(),
        updateTime: new Date().toISOString()
      }
    ];
    
    // 尝试从localStorage获取数据
    let localArchives = [];
    try {
      const storedInfo = localStorage.getItem('archivesList') || '[]';
      const parsedInfoList = JSON.parse(storedInfo);
      if (Array.isArray(parsedInfoList)) {
        localArchives = parsedInfoList;
        console.log('从本地存储获取到档案列表：', localArchives);
      }
    } catch (storageError) {
      console.error('从本地存储获取档案列表失败:', storageError);
      localArchives = [];
    }
    
    // 合并默认数据和本地存储的数据，避免之前存在的内容消失
    // 使用 Map 来存储档案，避免重复
    const archivesMap = new Map();
    
    // 先添加默认数据
    defaultArchives.forEach(item => {
      archivesMap.set(item.id, item);
    });
    
    // 再添加本地存储的数据，覆盖重复的默认数据
    localArchives.forEach(item => {
      archivesMap.set(item.id, item);
    });
    
    // 转换为数组
    const archives = Array.from(archivesMap.values());
    
    // 打印所有档案的id和类型
    console.log('所有档案的id和类型:');
    archives.forEach((item, index) => {
      console.log(`档案${index + 1}: id=${item.id}, 类型=${typeof item.id}, childName=${item.childName}`);
    });
    
    // 尝试多种方式查找档案
    console.log('尝试查找ID为', id, '的档案：');
    
    // 方式1：使用Number转换比较
    const archiveData1 = archives.find(item => Number(item.id) === id);
    console.log('方式1（Number转换）查找结果:', archiveData1);
    
    // 方式2：直接比较
    const archiveData2 = archives.find(item => item.id === id);
    console.log('方式2（直接比较）查找结果:', archiveData2);
    
    // 方式3：使用字符串比较
    const archiveData3 = archives.find(item => String(item.id) === String(route.params.id));
    console.log('方式3（字符串比较）查找结果:', archiveData3);
    
    // 使用方式3的结果，最可靠
    const archiveData = archiveData3 || archiveData1 || archiveData2;
    
    if (!archiveData) {
      console.error('未找到ID为', id, '的档案');
      message.error('未找到该档案，ID：' + id);
      // 重定向回档案列表页
      setTimeout(() => {
        router.push('/archives');
      }, 1500);
      return;
    }
    
    console.log('获取档案详情数据：', archiveData);
    
    // 填充档案详情，格式化数组字段
    archive.value = {
      id: archiveData.id,
      childName: archiveData.childName || '',
      age: archiveData.age || '',
      disabilityType: formatArrayField(archiveData.disabilityType),
      preferences: formatArrayField(archiveData.preferences),
      communicationMethods: formatArrayField(archiveData.communicationMethods),
      createTime: formatDateTime(archiveData.createTime),
      updateTime: formatDateTime(archiveData.updateTime)
    };
    
    console.log('填充档案详情后的archive.value：', archive.value);
  } catch (error) {
    console.error('获取档案详情失败：', error);
    console.error('错误堆栈：', error.stack);
    message.error('获取档案详情失败：' + error.message);
    // 重定向回档案列表页
    setTimeout(() => {
      router.push('/archives');
    }, 1500);
  } finally {
    loading.value = false;
  }
};

// 编辑档案
const handleEdit = () => {
  router.push(`/archives/edit/${archive.value.id}`);
};

// 删除档案
const handleDelete = () => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除档案「${archive.value.childName}」吗？`,
    onOk: async () => {
      loading.value = true;
      try {
        // 从localStorage获取现有档案数据
        const storedArchives = localStorage.getItem('archivesList') || '[]';
        const archives = JSON.parse(storedArchives);
        
        // 过滤掉要删除的档案
        const updatedArchives = archives.filter(item => item.id !== archive.value.id);
        
        // 保存到localStorage
        localStorage.setItem('archivesList', JSON.stringify(updatedArchives));
        
        message.success('档案删除成功');
        router.push('/archives');
      } catch (error) {
        message.error('档案删除失败：' + error.message);
      } finally {
        loading.value = false;
      }
    }
  });
};

// 返回列表
const handleBack = () => {
  router.push('/archives');
};

// 页面挂载时获取档案详情
onMounted(() => {
  getArchiveDetail();
});
</script>

<style scoped>
.archive-detail-view {
  height: 100%;
}

.detail-card {
  margin-top: 24px;
  max-width: 600px;
}

.info-row {
  display: flex;
  margin-bottom: 16px;
  align-items: center;
}

.label {
  width: 120px;
  font-weight: bold;
}

.value {
  flex: 1;
}

.action-buttons {
  margin-top: 24px;
  display: flex;
  justify-content: flex-start;
}
</style>