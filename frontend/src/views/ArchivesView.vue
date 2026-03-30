<template>
  <div class="archives-view">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>档案管理</h1>
      <div class="header-divider"></div>
    </div>

    <!-- 卡片容器 -->
    <div class="archives-card">
      <!-- 卡片头部 -->
      <div class="card-header">
        <h2 class="card-title">档案列表</h2>
        <a-button type="primary" class="add-button" @click="handleAdd">
          <plus-outlined /> 添加档案
        </a-button>
      </div>

      <!-- 表格内容 -->
      <div class="table-container">
        <a-table
          :columns="columns"
          :data-source="dataSource"
          :pagination="pagination"
          :row-key="(record) => record.id"
          @change="handleTableChange"
          :bordered="false"
          size="middle"
          :scroll="{ x: 1400 }"
          class="archives-table"
        >
          <template #bodyCell="{ column, record, index }">
            <template v-if="column.key === 'index'">
              <div class="index-cell">{{ index + 1 }}</div>
            </template>
            <template v-if="column.key === 'uniqueNumber'">
              <div class="number-cell">S{{ record.id }}</div>
            </template>
            <template v-if="column.key === 'childName'">
              <a @click="handleView(record)" class="name-link">{{ record.childName }}</a>
            </template>
            <template v-if="column.key === 'disabilityType'">
              <div class="tag-cell">
                {{ formatArrayField(record.disabilityType) }}
              </div>
            </template>
            <template v-if="column.key === 'preferences'">
              <div class="tag-cell">
                {{ formatArrayField(record.preferences) }}
              </div>
            </template>
            <template v-if="column.key === 'communicationMethods'">
              <div class="tag-cell">
                {{ formatArrayField(record.communicationMethods) }}
              </div>
            </template>
            <template v-if="column.key === 'createTime'">
              <div class="time-cell">{{ formatDateTime(record.createTime) }}</div>
            </template>
            <template v-if="column.key === 'action'">
              <div class="action-cell">
                <a-button type="primary" size="small" class="edit-btn" @click="handleEdit(record)">
                  编辑
                </a-button>
                <a-button danger size="small" class="delete-btn" @click="handleDelete(record)">
                  删除
                </a-button>
              </div>
            </template>
          </template>
        </a-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { PlusOutlined } from '@ant-design/icons-vue';
import { message, Modal } from 'ant-design-vue';
import api from '../api';

const router = useRouter();
const route = useRoute();

// 数据列表
const dataSource = ref([]);

// 分页配置
const pagination = ref({
  pageSize: 10,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total, range) => `${range[0]}-${range[1]} 共 ${total} 条`,
  current: 1,
  total: 0
});

// 查询参数
const queryParams = ref({
  page: 1,
  pageSize: 10
});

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

// 格式化日期时间，将ISO格式转换为更友好的格式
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

// 表格列配置
const columns = [
  {
    title: '序号',
    key: 'index',
    width: 50
  },
  {
    title: '儿童姓名',
    dataIndex: 'childName',
    key: 'childName'
  },
  {
    title: '年龄',
    dataIndex: 'age',
    key: 'age',
    width: 80
  },
  {
    title: '残疾类型',
    dataIndex: 'disabilityType',
    key: 'disabilityType'
  },
  {
    title: '兴趣爱好',
    dataIndex: 'preferences',
    key: 'preferences'
  },
  {
    title: '沟通方式',
    dataIndex: 'communicationMethods',
    key: 'communicationMethods'
  },
  {
    title: '创建时间',
    dataIndex: 'createTime',
    key: 'createTime'
  },
  {
    title: '操作',
    key: 'action',
    width: 160
  }
];

// 模拟档案数据
const mockArchives = [
  {
    id: 1,
    userId: 1,
    childName: '测试儿童1',
    age: 8,
    disabilityType: '["自闭症"]',
    preferences: null,
    sensitivePoints: null,
    communicationMethods: null,
    otherInfo: null,
    createTime: '2025-12-12T20:36:27',
    updateTime: '2025-12-12T20:36:27'
  },
  {
    id: 2,
    userId: 1,
    childName: '测试儿童2',
    age: 10,
    disabilityType: '["唐氏综合征"]',
    preferences: null,
    sensitivePoints: null,
    communicationMethods: null,
    otherInfo: null,
    createTime: '2025-12-13T20:36:27',
    updateTime: '2025-12-13T20:36:27'
  }
];

// 获取档案列表
const getArchivesList = async () => {
  try {
    console.log('开始获取档案列表...');
    
    // 调用API获取档案列表
    const response = await api.getArchivesList(queryParams.value);
    
    console.log('API返回数据：', response);
    
    // 处理API返回的数据
    let archives = [];
    
    // 正确处理后端返回格式：{ "success": true, "data": [档案列表] }
    if (response && response.success) {
      if (response.data && Array.isArray(response.data)) {
        archives = response.data;
        console.log('成功获取档案列表，共', archives.length, '条记录');
      } else {
        console.error('response.data不是数组，类型：', typeof response.data);
        archives = [];
      }
    } else {
      console.error('API返回数据格式不正确，缺少success字段或success为false');
      console.error('API返回消息：', response.message || '未知错误');
      archives = [];
    }
    
    // 更新数据源
    console.log('更新数据源，共', archives.length, '条记录');
    dataSource.value = archives;
    pagination.value.total = archives.length;
    console.log('数据源内容：', dataSource.value);
    
  } catch (error) {
    console.error('获取档案列表失败：', error);
    message.error('获取档案列表失败：' + (error.message || '未知错误'));
    dataSource.value = [];
    pagination.value.total = 0;
  }
};

// 处理表格分页变化
const handleTableChange = (paginationChange) => {
  console.log('处理表格分页变化，paginationChange：', paginationChange);
  // 更新查询参数
  queryParams.value.page = paginationChange.current;
  queryParams.value.pageSize = paginationChange.pageSize;
  
  // 更新分页配置
  pagination.value.current = paginationChange.current;
  pagination.value.pageSize = paginationChange.pageSize;
  
  // 重新获取数据
  getArchivesList();
};

// 处理添加档案
const handleAdd = () => {
  router.push('/archives/create');
};

// 处理编辑档案
const handleEdit = (record) => {
  router.push(`/archives/edit/${record.id}`);
};

// 处理查看档案详情
const handleView = (record) => {
  router.push(`/archives/${record.id}`);
};

// 处理删除档案
const handleDelete = (record) => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除档案「${record.childName}」吗？`,
    onOk: async () => {
      try {
        // 调用后端API删除档案
        const response = await api.deleteArchive(record.id);
        
        // 检查后端返回的状态
        if (response && response.success) {
          message.success('档案删除成功');
          getArchivesList();
        } else {
          message.error('档案删除失败：' + (response.message || '未知错误'));
        }
      } catch (error) {
        message.error('档案删除失败：' + (error.message || '未知错误'));
        console.error('删除档案失败:', error);
      }
    }
  });
};

// 页面挂载时获取档案列表
onMounted(() => {
  getArchivesList();
});

// 监听路由变化，当从其他页面跳转回来时重新获取档案列表
watch(
  () => route.path,
  (newPath, oldPath) => {
    if (newPath === '/archives') {
      getArchivesList();
    }
  }
);
</script>

<style scoped>
.archives-view {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 40px 20px;
  animation: fadeIn 0.6s ease;
  display: flex;
  flex-direction: column;
}

/* 页面标题 */
.page-header {
  margin-bottom: 40px;
  text-align: center;
}

.page-header h1 {
  font-size: 36px;
  font-weight: 700;
  color: #333;
  margin: 0 0 20px 0;
  letter-spacing: -0.5px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 2px 4px rgba(102, 126, 234, 0.1);
}

.header-divider {
  width: 80px;
  height: 4px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  margin: 0 auto;
  opacity: 0.8;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

/* 卡片容器 */
.archives-card {
  background: rgba(255, 255, 255, 0.95);
  border: none;
  border-radius: 20px;
  padding: 40px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  margin: 0 auto;
  width: 100%;
  max-width: none;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.archives-card:hover {
  box-shadow: 0 12px 48px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

/* 卡片头部 */
.card-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.15);
}

.card-title {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 16px;
  justify-content: center;
}

.card-title::before {
  content: '';
  width: 6px;
  height: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 3px;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

/* 添加按钮 */
.add-button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 50px;
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 600;
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  display: flex;
  align-items: center;
  gap: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.add-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  color: white;
}

.add-button:active {
  transform: translateY(-1px);
}

/* 表格容器 */
.table-container {
  background: white;
  border-radius: 16px;
  padding: 18px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  overflow-x: auto;
  overflow-y: hidden;
  border: 1px solid rgba(102, 126, 234, 0.1);
  -webkit-overflow-scrolling: touch;
  flex: 1;
  min-height: 0;
}

/* 档案表格 */
.archives-table {
  background: transparent;
}

.archives-table :deep(.ant-table) {
  background: transparent;
  border-radius: 12px;
  width: 100%;
  min-width: 1200px;
  table-layout: auto;
}

/* 表格样式覆盖 */
.archives-table :deep(.ant-table-thead > tr > th) {
  background: linear-gradient(135deg, #2f80ed 0%, #1b4fbe 100%);
  border-bottom: none;
  font-weight: 600;
  color: white;
  padding: 16px 16px;
  font-size: 15px;
  line-height: 1.35;
  letter-spacing: 0.2px;
  text-align: center;
  white-space: nowrap;
}

.archives-table :deep(.ant-table-thead > tr > th:first-child) {
  border-radius: 8px 0 0 8px;
}

.archives-table :deep(.ant-table-thead > tr > th:last-child) {
  border-radius: 0 8px 8px 0;
}

.archives-table :deep(.ant-table-tbody > tr) {
  transition: all 0.3s ease;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: white;
}

.archives-table :deep(.ant-table-tbody > tr:nth-child(even)) {
  background: rgba(102, 126, 234, 0.02);
}

.archives-table :deep(.ant-table-tbody > tr:hover) {
  background: rgba(102, 126, 234, 0.08);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.15);
}

.archives-table :deep(.ant-table-tbody > tr > td) {
  padding: 14px 16px;
  font-size: 14px;
  color: #555;
  border-bottom: none;
  text-align: center;
  vertical-align: middle;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 表格单元格样式 */
.index-cell {
  font-weight: 500;
  color: #999;
  font-size: 13px;
}

.number-cell {
  font-weight: 600;
  color: #2f80ed;
  background: rgba(47, 128, 237, 0.12);
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 13px;
  display: inline-block;
}

.name-link {
  color: #2f80ed;
  font-weight: 500;
  transition: all 0.3s ease;
}

.name-link:hover {
  color: #1b4fbe;
  text-decoration: underline;
}

.tag-cell {
  display: inline-block;
  background: rgba(47, 128, 237, 0.12);
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 13px;
  color: #555;
}

.time-cell {
  color: #999;
  font-size: 13px;
}

/* 操作按钮 */
.action-cell {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: center;
  flex-wrap: nowrap;
  min-width: 0;
}

.action-cell .ant-btn {
  border-radius: 50px !important;
  padding: 4px 12px !important;
  font-size: 12px !important;
  font-weight: 600 !important;
  transition: all 0.3s ease !important;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border: none !important;
  white-space: nowrap;
  min-width: 0;
  flex-shrink: 0;
}

.edit-btn {
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(82, 196, 26, 0.3);
}

.edit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(82, 196, 26, 0.4);
  background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%);
  color: white;
}

.delete-btn {
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.3);
}

.delete-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4);
  background: linear-gradient(135deg, #cf1322 0%, #ff4d4f 100%);
  color: white;
}

/* 分页样式 */
.archives-table :deep(.ant-pagination) {
  margin-top: 32px;
  text-align: center;
}

.archives-table :deep(.ant-pagination-item) {
  border: 1px solid rgba(102, 126, 234, 0.2);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  margin: 0 4px;
  transition: all 0.3s ease;
}

.archives-table :deep(.ant-pagination-item a) {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  font-weight: 600;
}

.archives-table :deep(.ant-pagination-item:hover) {
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.archives-table :deep(.ant-pagination-item-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.archives-table :deep(.ant-pagination-item-active a) {
  color: white;
}

.archives-table :deep(.ant-pagination-prev:hover .ant-pagination-item-link),
.archives-table :deep(.ant-pagination-next:hover .ant-pagination-item-link) {
  border-color: #667eea;
  color: #667eea;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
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
  .archives-view {
    padding: 20px 10px;
  }

  .page-header h1 {
    font-size: 28px;
  }
  
  .archives-card {
    padding: 20px;
  }
  
  .card-header {
    margin-bottom: 24px;
    padding-bottom: 20px;
  }

  .card-title {
    font-size: 20px;
  }

  .add-button {
    width: 100%;
    max-width: 280px;
    justify-content: center;
    padding: 12px 24px;
  }
  
  .table-container {
    padding: 12px;
    overflow-x: auto;
  }

  .archives-table :deep(.ant-table) {
    min-width: 1100px;
  }
  
  .action-cell {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .edit-btn,
  .delete-btn {
    width: auto;
    min-width: 52px;
    justify-content: center;
  }
}
</style>