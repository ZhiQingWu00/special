<template>
  <div class="logs-view">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>服务日志</h1>
      <div class="header-divider"></div>
    </div>
    
    <!-- 日志列表 -->
    <div class="logs-card">
      <!-- 卡片头部 -->
      <div class="card-header">
        <h2 class="card-title">日志列表</h2>
      </div>
      
      <!-- 顶部操作区 -->
      <div class="top-actions">
        <a-button type="primary" size="large" @click="handleAdd" class="add-log-btn">
          <plus-outlined /> 记录日志
        </a-button>
        <a-button type="default" @click="handleExport" class="export-btn">
          <download-outlined /> 导出日志
        </a-button>
        <a-button
          danger
          :disabled="selectedRowKeys.length === 0"
          @click="handleBatchDelete"
          class="batch-delete-btn"
        >
          批量删除
        </a-button>
      </div>
      
      <!-- 日志列表 -->
      <div class="table-container">
        <a-table
          :columns="columns"
          :data-source="dataSource"
          :pagination="pagination"
          @change="handlePageChange"
          :row-key="(record) => record.id"
          :scroll="{ x: 1700 }"
          :bordered="false"
          :row-selection="rowSelection"
          class="logs-table"
        >
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'action'">
              <div class="action-cell">
                <a-button type="primary" size="small" @click="handleView(record)" class="view-btn">
                  查看
                </a-button>
                <a-button type="default" size="small" @click="handleEdit(record)" class="edit-btn">
                  编辑
                </a-button>
                <a-button danger size="small" @click="handleDelete(record)" class="delete-btn">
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
import { ref, onMounted, watch, computed } from 'vue';
import { PlusOutlined, SearchOutlined, DownloadOutlined } from '@ant-design/icons-vue';
import { message, Modal, Statistic, Card, Row, Col } from 'ant-design-vue';
import router from '../router';
import api from '../api';

// 数据
const dataSource = ref([]);
const allLogs = ref([]);
const selectedRowKeys = ref([]);
const selectedRowMap = ref({});

// 服务对象列表
const profiles = ref([]);

// 分页配置
const pagination = ref({
  pageSize: 10,
  showSizeChanger: true,
  showQuickJumper: true,
  showTotal: (total, range) => `${range[0]}-${range[1]} 共 ${total} 条`
});

const rowSelection = computed(() => ({
  selectedRowKeys: selectedRowKeys.value,
  preserveSelectedRowKeys: true,
  onChange: (keys, rows) => {
    const nextMap = { ...selectedRowMap.value };
    rows.forEach((row) => {
      nextMap[String(row.id)] = row;
    });
    Object.keys(nextMap).forEach((id) => {
      if (!keys.map(String).includes(id)) {
        delete nextMap[id];
      }
    });
    selectedRowMap.value = nextMap;
    selectedRowKeys.value = keys;
  }
}));

// 表格列配置
const columns = [
  {
    title: '日志ID',
    dataIndex: 'id',
    key: 'id',
    width: 120,
    customRender: ({ index }) => `${index + 1}`
  },
  { title: '服务日期', dataIndex: 'serviceDate', key: 'serviceDate', width: 120 },
  {
    title: '服务对象',
    dataIndex: 'profileId',
    key: 'profileName',
    width: 150,
    customRender: ({ text, record }) => {
      const profileId = Number(text);
      const profile = profiles.value.find(p => Number(p.id) === profileId);
      // 只显示姓名
      return record.profileName || profile?.name || '';
    }
  },
  {
    title: '活动内容',
    dataIndex: 'activities',
    key: 'activities',
    width: 180,
    ellipsis: true
  },
  {
    title: '积极行为',
    dataIndex: 'positiveBehaviors',
    key: 'positiveBehaviors',
    width: 150,
    ellipsis: true
  },
  {
    title: '挑战',
    dataIndex: 'challenges',
    key: 'challenges',
    width: 150,
    ellipsis: true
  },
  {
    title: '反思',
    dataIndex: 'reflections',
    key: 'reflections',
    width: 150,
    ellipsis: true
  },
  {
    title: '服务时长',
    dataIndex: 'serviceHours',
    key: 'serviceHours',
    width: 100,
    customRender: ({ text }) => `${text} 小时`
  },
  {
    title: '记录时间',
    dataIndex: 'createTime',
    key: 'createTime',
    width: 160,
    ellipsis: true
  },
  {
    title: '操作',
    key: 'action',
    width: 180,
    align: 'center'
  }
];

// 获取服务对象列表
const fetchProfiles = async () => {
  try {
    // 调用后端API获取服务对象列表
    const response = await api.getArchivesList();
    let profilesData = [];
    
    console.log('获取服务对象列表成功:', response);
    
    // 处理不同的数据格式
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
    
    // 更新服务对象列表，过滤掉无效元素
    profiles.value = profilesData.filter(profile => {
      // 确保profile是对象且有id属性
      return typeof profile === 'object' && profile !== null && profile.id;
    });
    // 将childName映射为name，id映射为idNumber，添加唯一编号uniqueNumber
    profiles.value = profiles.value.map(profile => ({
      ...profile,
      name: profile.childName || profile.name || `服务对象${profile.id}`,
      idNumber: `ID-${profile.id}`,
      uniqueNumber: `VOL-${profile.id}` // 生成唯一编号，例如：VOL-{id}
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

// 获取服务日志列表
const fetchServiceLogs = async (pageNum = 1, pageSize = 10) => {
  console.log('开始获取服务日志列表');
  try {
    // 确保先获取最新的服务对象列表
    await fetchProfiles();
    
    // 调用后端API获取服务日志
    const response = await api.getCurrentUserServiceLogs(pageNum, pageSize);
    const logs = response.data || [];
    
    console.log('获取服务日志数据成功:', logs);
    
    // 更新UI
    dataSource.value = logs;
    pagination.value.total = response.total || logs.length;
    pagination.value.current = pageNum;
    pagination.value.pageSize = pageSize;
    // 保留跨分页勾选，不在这里清空
    
    // 保存当前页数据到allLogs（用于导出功能）
    allLogs.value = logs;
    
    console.log('设置分页总数：', pagination.value.total);
  } catch (error) {
    console.error('获取服务日志失败:', error);
    console.error('错误详情:', error.response?.data || error.message || error);
    dataSource.value = [];
    allLogs.value = [];
    message.error('获取服务日志失败：' + (error.message || '未知错误'));
  }
};

// 处理分页变化
const handlePageChange = (pagination) => {
  const { current, pageSize } = pagination;
  fetchServiceLogs(current, pageSize);
};

// 页面加载时获取数据
onMounted(() => {
  fetchProfiles();
  fetchServiceLogs();
});

// 处理添加日志
const handleAdd = () => {
  router.push('/logs/create');
};

// 处理查看日志详情
const handleView = (record) => {
  router.push(`/logs/${record.id}`);
};

// 处理编辑日志
const handleEdit = (record) => {
  router.push(`/logs/edit/${record.id}`);
};

// 处理删除日志
const handleDelete = (record) => {
  Modal.confirm({
    title: '确认删除',
    content: `确定要删除ID为${record.id}的服务日志吗？`,
    okText: '确认',
    okType: 'danger',
    cancelText: '取消',
    onOk: async () => {
      try {
        // 调用后端API删除服务日志
        await api.deleteServiceLog(record.id);
        
        // 更新UI，重新获取数据
        selectedRowKeys.value = selectedRowKeys.value.filter((id) => id !== record.id);
        delete selectedRowMap.value[String(record.id)];
        fetchServiceLogs();
        message.success('删除成功');
      } catch (error) {
        console.error('删除服务日志失败:', error);
        console.error('错误详情:', error.response?.data || error.message || error);
        // 重新获取数据，确保UI与后端数据同步
        fetchServiceLogs();
        message.error('删除服务日志失败：' + (error.message || '未知错误'));
      }
    }
  });
};

// 批量删除日志
const handleBatchDelete = () => {
  if (selectedRowKeys.value.length === 0) {
    message.warning('请选择要删除的服务日志');
    return;
  }

  const previewItems = selectedRowKeys.value.slice(0, 5).map((id) => {
    const row = selectedRowMap.value[String(id)];
    const dateLabel = row?.serviceDate || '未知日期';
    const profileId = row?.profileId;
    const profile = profiles.value.find((p) => Number(p.id) === Number(profileId));
    const profileLabel = row?.profileName || profile?.name || (profileId ? `服务对象${profileId}` : '未知对象');
    const activityLabel = row?.activities ? row.activities.slice(0, 20) : '';
    return `#${id} ${dateLabel} ${profileLabel}${activityLabel ? ` - ${activityLabel}` : ''}`;
  });

  const extraCount = selectedRowKeys.value.length - previewItems.length;
  const previewText = previewItems.length > 0 ? previewItems.join('；') : '';
  const extraText = extraCount > 0 ? `；另有 ${extraCount} 条` : '';

  Modal.confirm({
    title: '确认批量删除',
    content: `将删除选中的 ${selectedRowKeys.value.length} 条服务日志（不可恢复）：${previewText}${extraText}`,
    okText: '确认',
    okType: 'danger',
    cancelText: '取消',
    onOk: async () => {
      try {
        await Promise.all(
          selectedRowKeys.value.map((id) => api.deleteServiceLog(id))
        );
        message.success('批量删除成功');
        selectedRowKeys.value = [];
        selectedRowMap.value = {};
        fetchServiceLogs();
      } catch (error) {
        console.error('批量删除服务日志失败:', error);
        message.error('批量删除失败：' + (error.message || '未知错误'));
        fetchServiceLogs();
      }
    }
  });
};

// 导出服务日志为CSV格式
const handleExport = () => {
  try {
    // 1. 获取要导出的数据
    const logsToExport = allLogs.value;
    
    if (logsToExport.length === 0) {
      message.warning('没有可导出的服务日志');
      return;
    }
    
    // 2. 准备CSV表头和数据
    const headers = ['日志ID', '服务日期', '服务对象', '服务时长(小时)', '活动内容', '积极行为', '挑战', '反思', '下一步计划', '记录时间', '更新时间'];
    
    // 3. 转换数据为CSV行
    const rows = logsToExport.map(log => {
      // 获取服务对象名称
      const profile = profiles.value.find(p => p.id === log.profileId);
      const profileName = profile ? profile.name : `服务对象${log.profileId}`;
      
      return [
        log.id,
        log.serviceDate || '',
        profileName,
        log.serviceHours || 0,
        log.activities || '',
        log.positiveBehaviors || '',
        log.challenges || '',
        log.reflections || '',
        log.nextPlans || '',
        log.createTime || '',
        log.updateTime || ''
      ];
    });
    
    // 4. 生成CSV内容
    const csvContent = [
      headers.join(','), // 表头
      ...rows.map(row => row.map(cell => {
        // 处理包含逗号、引号和换行符的单元格
        if (typeof cell === 'string') {
          // 如果包含逗号、引号或换行符，需要用引号包裹
          if (cell.includes(',') || cell.includes('"') || cell.includes('\n')) {
            // 转义引号
            cell = cell.replace(/"/g, '""');
            return `"${cell}"`;
          }
        }
        return cell;
      }).join(',')) // 数据行
    ].join('\n');
    
    // 5. 创建下载链接
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);
    
    // 6. 设置下载属性
    link.setAttribute('href', url);
    link.setAttribute('download', `服务日志_${new Date().toISOString().split('T')[0]}.csv`);
    link.style.visibility = 'hidden';
    
    // 7. 添加到文档并点击下载
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    // 8. 清理URL对象
    URL.revokeObjectURL(url);
    
    message.success('服务日志导出成功');
  } catch (error) {
    console.error('导出服务日志失败:', error);
    message.error('导出服务日志失败：' + (error.message || '未知错误'));
  }
};
</script>

<style scoped>
/* 页面整体样式 */
.logs-view {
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

/* 日志列表样式 */
.logs-card {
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

.logs-card:hover {
  box-shadow: 0 12px 48px rgba(102, 126, 234, 0.15);
  transform: translateY(-2px);
}

/* 卡片头部 */
.card-header {
  margin-bottom: 32px;
  padding-bottom: 24px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.15);
  text-align: center;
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

/* 顶部操作区样式 */
.top-actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-bottom: 36px;
  flex-wrap: wrap;
}

/* 主要按钮样式 - 统一设计 */
.top-actions .ant-btn {
  border-radius: 50px;
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 600;
  border: none;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: inline-flex;
  align-items: center;
  gap: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.top-actions .ant-btn:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
  transform: translateY(-3px);
  color: white;
}

.top-actions .ant-btn:active {
  transform: translateY(-1px);
}

/* 记录日志按钮样式 */
.add-log-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.add-log-btn:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

/* 导出日志按钮样式 */
.export-btn {
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%) !important;
  color: #ffffff !important;
}

.export-btn:hover {
  background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%) !important;
}

.batch-delete-btn {
  border-radius: 50px;
  padding: 14px 32px;
  font-size: 16px;
  font-weight: 600;
  border: none;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: inline-flex;
  align-items: center;
  gap: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%) !important;
  color: #ffffff !important;
}

.batch-delete-btn:hover {
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.25);
  transform: translateY(-3px);
  background: linear-gradient(135deg, #cf1322 0%, #ff4d4f 100%) !important;
}

.batch-delete-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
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

/* 表格样式优化 */
.logs-table :deep(.ant-table) {
  background: transparent;
  border-radius: 12px;
  width: 100%;
  min-width: 1600px;
  table-layout: auto;
}

.logs-table :deep(.ant-table-thead > tr > th) {
  background: linear-gradient(135deg, #2f80ed 0%, #1b4fbe 100%);
  font-weight: 600;
  padding: 16px 16px;
  border-bottom: none;
  font-size: 15px;
  line-height: 1.35;
  letter-spacing: 0.2px;
  color: white;
  text-align: center;
  white-space: nowrap;
}

.logs-table :deep(.ant-table-thead > tr > th:first-child) {
  border-radius: 8px 0 0 8px;
}

.logs-table :deep(.ant-table-thead > tr > th:last-child) {
  border-radius: 0 8px 8px 0;
}

.logs-table :deep(.ant-table-tbody > tr) {
  transition: all 0.3s ease;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
  background: white;
}

.logs-table :deep(.ant-table-tbody > tr:nth-child(even)) {
  background: rgba(102, 126, 234, 0.02);
}

.logs-table :deep(.ant-table-tbody > tr:hover) {
  background: rgba(102, 126, 234, 0.08);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.15);
}

.logs-table :deep(.ant-table-tbody > tr > td) {
  padding: 14px 16px;
  border-bottom: none;
  font-size: 14px;
  color: #555;
  text-align: center;
  vertical-align: middle;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 操作按钮容器样式 */
.action-cell {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: center;
  flex-wrap: nowrap;
  min-width: 0;
}

/* 操作按钮样式 */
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

/* 查看按钮样式 */
.view-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3) !important;
}

.view-btn:hover {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%) !important;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4) !important;
  transform: translateY(-2px) !important;
}

/* 编辑按钮样式 */
.edit-btn {
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(82, 196, 26, 0.3) !important;
}

.edit-btn:hover {
  background: linear-gradient(135deg, #389e0d 0%, #52c41a 100%) !important;
  box-shadow: 0 4px 12px rgba(82, 196, 26, 0.4) !important;
  transform: translateY(-2px) !important;
}

/* 删除按钮样式 */
.delete-btn {
  background: linear-gradient(135deg, #ff4d4f 0%, #cf1322 100%) !important;
  color: white !important;
  box-shadow: 0 2px 8px rgba(255, 77, 79, 0.3) !important;
}

.delete-btn:hover {
  background: linear-gradient(135deg, #cf1322 0%, #ff4d4f 100%) !important;
  box-shadow: 0 4px 12px rgba(255, 77, 79, 0.4) !important;
  transform: translateY(-2px) !important;
}

/* 分页样式 */
.logs-table :deep(.ant-pagination) {
  margin-top: 32px;
  text-align: center;
}

.logs-table :deep(.ant-pagination-item) {
  border: 1px solid rgba(102, 126, 234, 0.2);
  border-radius: 50%;
  width: 40px;
  height: 40px;
  margin: 0 4px;
  transition: all 0.3s ease;
}

.logs-table :deep(.ant-pagination-item a) {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  font-weight: 600;
}

.logs-table :deep(.ant-pagination-item:hover) {
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.logs-table :deep(.ant-pagination-item-active) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.logs-table :deep(.ant-pagination-item-active a) {
  color: white;
}

.logs-table :deep(.ant-pagination-prev:hover .ant-pagination-item-link),
.logs-table :deep(.ant-pagination-next:hover .ant-pagination-item-link) {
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
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .logs-view {
    padding: 20px 10px;
  }
  
  .page-header h1 {
    font-size: 28px;
  }
  
  .logs-card {
    padding: 20px;
  }
  
  .card-header {
    margin-bottom: 24px;
    padding-bottom: 20px;
  }
  
  .card-title {
    font-size: 20px;
  }
  
  .top-actions {
    gap: 16px;
  }
  
  .top-actions .ant-btn {
    width: 100%;
    max-width: 280px;
    justify-content: center;
    padding: 12px 24px;
  }
  
  .table-container {
    padding: 12px;
    overflow-x: auto;
  }

  .logs-table :deep(.ant-table) {
    min-width: 1300px;
  }
  
  .logs-table :deep(.ant-table-thead > tr > th) {
    padding: 12px 8px;
    font-size: 12px;
  }
  
  .logs-table :deep(.ant-table-tbody > tr > td) {
    padding: 12px 8px;
    font-size: 12px;
  }
  
  .action-cell {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 6px;
  }
  
  .action-cell .ant-btn {
    width: auto;
    min-width: 52px;
    justify-content: center;
  }
  
  .logs-table :deep(.ant-pagination) {
    margin-top: 24px;
  }
}
</style>