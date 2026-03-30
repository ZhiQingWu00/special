<template>
  <div class="simulation-view">
    <h2>情景模拟</h2>
    <a-card title="模拟场景列表" class="simulation-card">
      <div class="action-bar">
        <a-button type="primary" @click="handleCreate">
          <template #icon>
            <plus-outlined />
          </template>
          新建场景
        </a-button>
      </div>
      <a-spin :spinning="loading">
        <div class="simulation-list">
          <a-card
            v-for="item in simulationList"
            :key="item.id"
            class="simulation-item"
            hoverable
          >
            <div class="simulation-image">
              <img :src="item.imageUrl || 'https://via.placeholder.com/300x200'" :alt="item.title" class="simulation-img" />
            </div>
            <div class="simulation-content">
              <h3 class="simulation-title" @click="handleStart(item)">{{ item.title }}</h3>
              <p class="simulation-description" @click="handleStart(item)">{{ item.description }}</p>
              <div class="simulation-footer">
                <span class="simulation-type">{{ item.type }}</span>
                <div class="operation-buttons">
                  <a-button type="link" @click.stop="handleEdit(item)">
                    编辑
                  </a-button>
                  <a-button type="link" danger @click.stop="handleDelete(item)">
                    删除
                  </a-button>
                  <a-button type="primary" size="small" @click.stop="handleStart(item)">
                    开始模拟
                  </a-button>
                </div>
              </div>
            </div>
          </a-card>
          <div v-if="!loading && simulationList.length === 0" class="empty-state">
            <a-empty description="暂无模拟场景" />
          </div>
        </div>
      </a-spin>
      <div class="pagination" v-if="!loading && total > 0">
        <a-pagination
          :total="total"
          :page-size="pageSize"
          :current="currentPage"
          @change="handlePageChange"
        />
      </div>
    </a-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { PlusOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import api from '../api';

const router = useRouter();

// 数据
const simulationList = ref([]);
const loading = ref(false);
const error = ref(null);

// 分页配置
const total = ref(0);
const pageSize = ref(6);
const currentPage = ref(1);

const getScenarioId = (scenario) => {
  if (!scenario) return null;
  return scenario.id ?? scenario.scenarioId ?? scenario.simulationId ?? null;
};

const normalizeScenario = (scenario) => {
  const normalizedId = getScenarioId(scenario);
  return {
    ...scenario,
    id: normalizedId,
    options: Array.isArray(scenario?.options) ? scenario.options : []
  };
};

const resolveScenarioImage = (scenario) => {
  const title = String(scenario?.title || '').toLowerCase();
  const type = String(scenario?.type || '').toLowerCase();

  if (title.includes('沟通') || title.includes('交流') || type.includes('沟通')) {
    return '/images/simulation/communicate.png';
  }
  if (title.includes('喂') || title.includes('吃') || title.includes('餐') || title.includes('饮食') || type.includes('饮食')) {
    return '/images/simulation/food.png';
  }
  if (title.includes('情绪') || type.includes('情绪')) {
    return '/images/simulation/emotion.png';
  }
  if (title.includes('互动') || type.includes('互动')) {
    return '/images/simulation/interact.png';
  }
  if (title.includes('运动') || title.includes('体育') || type.includes('运动')) {
    return '/images/simulation/sport.png';
  }

  return '/images/simulation/empire.png';
};

const withScenarioImage = (scenario) => {
  if (scenario?.imageUrl) {
    return scenario;
  }
  return {
    ...scenario,
    imageUrl: resolveScenarioImage(scenario)
  };
};

const saveScenariosToLocal = (scenarios) => {
  try {
    const stored = localStorage.getItem('simulationList') || '[]';
    const parsed = JSON.parse(stored);
    const existingList = Array.isArray(parsed) ? parsed.map(normalizeScenario) : [];
    const existingMap = new Map(existingList.map(item => [String(item.id), item]));

    const normalized = scenarios
      .map(normalizeScenario)
      .filter(item => item.id !== null && item.id !== undefined && item.id !== '')
      .map(item => {
        const existing = existingMap.get(String(item.id));
        if (existing && (!item.options || item.options.length === 0)) {
          return {
            ...item,
            options: existing.options
          };
        }
        return item;
      });

    localStorage.setItem('simulationList', JSON.stringify(normalized));
  } catch (storageError) {
    console.error('写入本地场景失败:', storageError);
  }
};

const clearLocalScenarios = () => {
  try {
    localStorage.removeItem('simulationList');
  } catch (storageError) {
    console.error('清理本地场景失败:', storageError);
  }
};

// 获取模拟场景列表
const fetchSimulationList = async () => {
  loading.value = true;
  error.value = null;
  try {
    const apiResponse = await api.getScenarioList();
    const apiList = Array.isArray(apiResponse)
      ? apiResponse
      : (Array.isArray(apiResponse?.data) ? apiResponse.data : []);

    const normalizedApiList = apiList
      .map(normalizeScenario)
      .map(withScenarioImage)
      .filter(item => item.id !== null && item.id !== undefined && item.id !== '');

    let localList = [];
    try {
      const stored = localStorage.getItem('simulationList') || '[]';
      const parsed = JSON.parse(stored);
      localList = Array.isArray(parsed)
        ? parsed.map(normalizeScenario).map(withScenarioImage).filter(item => item.id !== null && item.id !== undefined && item.id !== '')
        : [];
    } catch (storageError) {
      console.error('读取本地场景失败:', storageError);
      localList = [];
    }

    const merged = [...normalizedApiList];
    const existingIds = new Set(normalizedApiList.map(item => String(item.id)));
    localList.forEach((item) => {
      const key = String(item.id);
      if (!existingIds.has(key)) {
        merged.push(item);
        existingIds.add(key);
      }
    });

    if (normalizedApiList.length > 0) {
      simulationList.value = normalizedApiList;
      total.value = normalizedApiList.length;
      saveScenariosToLocal(normalizedApiList);
      return;
    }

    if (localList.length > 0) {
      simulationList.value = localList;
      total.value = localList.length;
      return;
    }

    // 尝试从localStorage获取用户创建的数据
    let userCreatedScenarios = [];
    try {
      const storedInfo = localStorage.getItem('simulationList') || '[]';
      const localInfoList = JSON.parse(storedInfo);
      if (Array.isArray(localInfoList)) {
        userCreatedScenarios = localInfoList;
      }
    } catch (storageError) {
      console.error('从localStorage获取场景列表失败:', storageError);
      userCreatedScenarios = [];
    }
    
    simulationList.value = userCreatedScenarios.map(normalizeScenario).map(withScenarioImage);
    total.value = simulationList.value.length;
    
  } catch (err) {
    error.value = '获取模拟场景列表失败';
    console.error('获取模拟场景列表失败:', err);

    clearLocalScenarios();
    simulationList.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

// 处理开始模拟
const handleStart = (item) => {
  const scenarioId = getScenarioId(item);
  if (!scenarioId) {
    message.error('场景ID缺失，无法开始模拟');
    return;
  }
  router.push(`/simulation/${scenarioId}`);
};

// 处理创建场景
const handleCreate = () => {
  router.push('/simulation/create');
};

// 处理编辑场景
const handleEdit = (item) => {
  const scenarioId = getScenarioId(item);
  if (!scenarioId) {
    message.error('场景ID缺失，无法编辑');
    return;
  }
  router.push(`/simulation/edit/${scenarioId}`);
};

// 处理删除场景
const handleDelete = async (item) => {
  const scenarioId = getScenarioId(item);
  if (!scenarioId) {
    message.error('场景ID缺失，无法删除');
    return;
  }

  // 弹出确认对话框
  if (confirm(`确定要删除场景"${item.title}"吗？`)) {
    try {
      // 调用API删除场景
      await api.deleteScenario(scenarioId);
      console.log('删除场景成功');

      // 更新localStorage
      try {
        const storedInfo = localStorage.getItem('simulationList') || '[]';
        const infoList = JSON.parse(storedInfo);
        const updatedInfoList = Array.isArray(infoList)
          ? infoList.filter(info => String(getScenarioId(info)) !== String(scenarioId))
          : [];
        localStorage.setItem('simulationList', JSON.stringify(updatedInfoList));
      } catch (storageError) {
        console.error('从localStorage删除场景失败:', storageError);
      }

      simulationList.value = simulationList.value.filter(
        info => String(getScenarioId(info)) !== String(scenarioId)
      );
      total.value = simulationList.value.length;
      message.success('场景删除成功');
    } catch (error) {
      console.error('删除场景失败:', error);

      try {
        const storedInfo = localStorage.getItem('simulationList') || '[]';
        const infoList = JSON.parse(storedInfo);
        const updatedInfoList = Array.isArray(infoList)
          ? infoList.filter(info => String(getScenarioId(info)) !== String(scenarioId))
          : [];
        localStorage.setItem('simulationList', JSON.stringify(updatedInfoList));
        simulationList.value = simulationList.value.filter(
          info => String(getScenarioId(info)) !== String(scenarioId)
        );
        total.value = simulationList.value.length;
        message.success('场景删除成功（本地）');
      } catch (storageError) {
        console.error('删除场景失败:', storageError);
        message.error('删除场景失败，请稍后重试');
      }
    }
  }
};

// 处理分页变化
const handlePageChange = (page) => {
  currentPage.value = page;
  fetchSimulationList();
};

// 页面加载时获取数据
onMounted(() => {
  fetchSimulationList();
});
</script>

<style scoped>
.simulation-view {
  height: 100%;
}

.simulation-card {
  margin-top: 24px;
}

.simulation-list {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
  gap: 16px;
}

.simulation-item {
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
}

.simulation-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.simulation-image {
  height: 200px;
  overflow: hidden;
}

.simulation-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: all 0.3s ease;
}

.simulation-item:hover .simulation-img {
  transform: scale(1.05);
}

.simulation-content {
  padding: 16px;
  flex: 1;
  display: flex;
  flex-direction: column;
}

.simulation-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 8px 0;
}

.simulation-description {
  color: #595959;
  font-size: 14px;
  margin: 0 0 16px 0;
  flex: 1;
}

.action-bar {
  margin-bottom: 16px;
  display: flex;
  justify-content: flex-end;
}

.simulation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.operation-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
}

.simulation-type {
  background-color: #f6ffed;
  color: #52c41a;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.pagination {
  margin-top: 24px;
  text-align: center;
}

.empty-state {
  grid-column: 1 / -1;
  padding: 40px 0;
  text-align: center;
}
</style>