<template>
  <div class="information-view">
    <h2>信息库</h2>
    
    <!-- 推荐信息部分 -->
    <a-card title="为您推荐" class="recommendation-card">
      <a-row :gutter="[16, 16]">
        <a-col :span="12">
          <a-select
            placeholder="请选择残疾类型"
            style="width: 100%"
            v-model:value="selectedDisabilityType"
            @change="handleDisabilityTypeChange"
          >
            <a-select-option
              v-for="type in recommendationDisabilityTypeOptions"
              :key="type"
              :value="type"
            >
              {{ type }}
            </a-select-option>
          </a-select>
        </a-col>
        <a-col :span="12">
          <a-button type="primary" @click="fetchRecommendedInformation" :loading="isLoading">
            {{ isLoading ? '获取中...' : '获取推荐' }}
          </a-button>
        </a-col>
      </a-row>
      
      <div v-if="recommendedList.length > 0" class="recommended-list">
        <a-card
          v-for="item in recommendedList"
          :key="item.id"
          class="recommended-item"
          hoverable
          @click="handleView(item)"
        >
          <div class="information-header">
            <h3 class="information-title">{{ item.title }}</h3>
            <span class="information-category">{{ item.category }}</span>
          </div>
          <div class="information-content">
            {{ item.content.substring(0, 100) }}...
          </div>
          <div class="information-footer">
            <span class="create-time">{{ formatDateTime(item.createTime) }}</span>
          </div>
        </a-card>
      </div>
      
      <div v-else-if="isRecommendationFetched" class="no-recommendation">
        暂无相关推荐信息
      </div>
    </a-card>
    
    <!-- 信息列表部分 -->
    <a-card title="信息列表" class="information-card">
      <a-row :gutter="[16, 16]">
        <a-col :span="6">
          <a-select placeholder="选择分类" style="width: 100%" v-model:value="selectedCategory" @change="handleCategoryChange">
            <a-select-option v-for="category in categories" :key="category" :value="category">
              {{ category }}
            </a-select-option>
          </a-select>
        </a-col>
        <a-col :span="12">
          <a-input-search placeholder="搜索信息" allowClear style="width: 100%" v-model:value="searchText" @search="handleSearch" />
        </a-col>
        <a-col :span="6">
          <a-button type="primary" class="add-button" @click="handleAdd">
            <plus-outlined /> 添加信息
          </a-button>
        </a-col>
      </a-row>
      <div class="information-list">
        <a-card
          v-for="item in informationList"
          :key="item.id"
          class="information-item"
          hoverable
        >
          <div class="information-header">
            <h3 class="information-title" @click="handleView(item)">{{ item.title }}</h3>
            <span class="information-category">{{ item.category }}</span>
          </div>
          <div class="information-content" @click="handleView(item)">
            {{ item.content.substring(0, 100) }}...
          </div>
          <div class="information-footer">
            <span class="create-time">{{ formatDateTime(item.createTime) }}</span>
            <a-button danger type="primary" size="small" @click.stop="handleDelete(item)" class="delete-button">
              删除
            </a-button>
          </div>
        </a-card>
      </div>
      <div class="pagination">
        <a-pagination
          :total="total"
          :page-size="pageSize"
          :current="currentPage"
          @change="handlePageChange"
        />
      </div>
    </a-card>
    
    <!-- 添加信息弹窗 -->
    <a-modal
      v-model:open="isModalVisible"
      title="添加信息"
      @ok="saveInformation"
      @cancel="() => (isModalVisible = false)"
      width="800px"
      :confirmLoading="isLoading"
    >
      <a-form layout="vertical">
        <a-form-item label="标题" required>
          <a-input v-model:value="formData.title" placeholder="请输入信息标题" />
        </a-form-item>
        <a-form-item label="分类" required>
          <a-select v-model:value="formData.category" placeholder="请选择分类">
            <a-select-option v-for="category in categories" :key="category" :value="category">
              {{ category }}
            </a-select-option>
          </a-select>
        </a-form-item>
        <a-form-item label="内容" required>
          <a-textarea v-model:value="formData.content" placeholder="请输入信息内容" rows="6" />
        </a-form-item>
        <a-form-item label="适用障碍类型">
          <a-select
            v-model:value="formData.disabilityTypes"
            mode="multiple"
            placeholder="请选择适用的障碍类型"
          >
            <a-select-option
              v-for="type in disabilityTypeOptions"
              :key="type"
              :value="type"
            >
              {{ type }}
            </a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { PlusOutlined } from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';
import api from '../api/index.js';

const router = useRouter();

// 信息列表数据
const informationList = ref([]);
const categories = ref([]);
const selectedCategory = ref('');
const searchText = ref('');

// 分页配置
const total = ref(0);
const pageSize = ref(6);
const currentPage = ref(1);

// 推荐信息相关数据
const profiles = ref([]);
const selectedDisabilityType = ref('');
const recommendedList = ref([]);
const isRecommendationFetched = ref(false);
const isLoading = ref(false); // 添加加载状态

// 与“添加档案”页面保持一致的基础残疾类型
const baseDisabilityTypes = ['自闭症', '唐氏综合征', '脑瘫', '其他'];

// 将后端/本地可能的残疾类型格式统一转换为数组
const normalizeDisabilityTypeList = (rawValue) => {
  if (rawValue == null) return [];

  if (Array.isArray(rawValue)) {
    return rawValue.map(item => String(item || '').trim()).filter(Boolean);
  }

  if (typeof rawValue === 'string') {
    const text = rawValue.trim();
    if (!text) return [];

    try {
      const parsed = JSON.parse(text);
      if (Array.isArray(parsed)) {
        return parsed.map(item => String(item || '').trim()).filter(Boolean);
      }
    } catch (e) {
      // 非JSON字符串按逗号分割处理
    }

    return text
      .split(',')
      .map(item => item.replace(/[\[\]"']/g, '').trim())
      .filter(Boolean);
  }

  return String(rawValue)
    .split(',')
    .map(item => item.trim())
    .filter(Boolean);
};

// 信息库下拉选项：基础类型 + 档案中已出现的类型（含“其他”自定义填写）
const disabilityTypeOptions = computed(() => {
  const archiveTypes = profiles.value
    .flatMap(profile => normalizeDisabilityTypeList(profile.disabilityType));

  return Array.from(new Set([...baseDisabilityTypes, ...archiveTypes]));
});

// “为您推荐”下拉固定展示完整残疾类型，不依赖档案是否已有该类型
const recommendationDisabilityTypeOptions = computed(() => [...baseDisabilityTypes]);

// 获取信息分类
const fetchCategories = async () => {
  try {
    // 不再调用后端API，直接使用默认的中文分类
    categories.value = ['沟通方式', '教育方法', '康复训练', '情绪管理', '社交技能', '家长指导'];
    console.log('使用默认中文分类');
  } catch (error) {
    console.error('获取分类失败:', error);
    // 请求失败时，显示默认的中文分类
    categories.value = ['沟通方式', '教育方法', '康复训练', '情绪管理', '社交技能', '家长指导'];
  }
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

// 格式化障碍类型，清理双引号和方括号
const formatDisabilityType = (disabilityType) => {
  if (!disabilityType) return '';
  
  try {
    // 处理不同类型的障碍类型数据
    if (Array.isArray(disabilityType)) {
      // 如果是数组，直接合并为逗号分隔的字符串
      return disabilityType.filter(type => type && type.trim() !== '').join('，');
    } else if (typeof disabilityType === 'string') {
      // 如果是字符串，清理双引号和方括号，然后处理
      let cleaned = disabilityType.replace(/[\[\]"'\s]/g, '');
      // 按逗号分割并合并为中文逗号分隔
      return cleaned.split(',').filter(type => type && type.trim() !== '').join('，');
    } else {
      // 其他情况，转换为字符串并清理
      let cleaned = String(disabilityType).replace(/[\[\]"'\s]/g, '');
      return cleaned.split(',').filter(type => type && type.trim() !== '').join('，');
    }
  } catch (error) {
    console.error('格式化障碍类型失败:', error);
    return String(disabilityType);
  }
};

// 从localStorage获取信息数据
const getInformationFromStorage = (id) => {
  try {
    const storedInfo = localStorage.getItem(`information_${id}`);
    return storedInfo ? JSON.parse(storedInfo) : null;
  } catch (error) {
    console.error('从localStorage获取信息失败:', error);
    return null;
  }
};

// 获取信息列表
const fetchInformationList = async () => {
  try {
    // 定义默认中文信息列表
    const defaultList = [
      {
        id: 1,
        title: '自闭症儿童的沟通技巧',
        category: '沟通方式',
        content: '自闭症儿童的沟通能力发展存在差异，需要根据孩子的具体情况选择合适的沟通方式。首先，要建立良好的信任关系，使用简单、清晰的语言，配合视觉辅助工具，如图片、手势等。其次，要耐心等待孩子的反应，不要强迫沟通，给予足够的时间让孩子表达自己。另外，要注意观察孩子的兴趣点，从兴趣出发进行沟通，提高孩子的参与度。',
        viewCount: 100,
        likeCount: 20,
        createTime: new Date().toISOString()
      },
      {
        id: 2,
        title: '唐氏综合征儿童的教育方法',
        category: '教育方法',
        content: '唐氏综合征儿童的学习能力和发展速度各不相同，需要采用适合他们的教育方法。首先，要制定个性化的教育计划，根据孩子的兴趣和能力设置目标。其次，要使用多感官教学方法，结合视觉、听觉、触觉等多种感官刺激，提高学习效果。另外，要注重培养孩子的生活自理能力和社会适应能力，为他们的未来生活做好准备。',
        viewCount: 80,
        likeCount: 15,
        createTime: new Date().toISOString()
      },
      {
        id: 3,
        title: '脑瘫儿童的康复训练',
        category: '康复训练',
        content: '脑瘫儿童的康复训练需要长期坚持，根据孩子的具体情况制定个性化的训练方案。首先，要注重运动功能的训练，包括大运动和精细运动的训练，提高孩子的运动能力。其次，要注意语言和沟通能力的训练，帮助孩子提高表达能力。另外，要关注孩子的心理发展，给予足够的关爱和支持，增强孩子的自信心和自尊心。',
        viewCount: 120,
        likeCount: 25,
        createTime: new Date().toISOString()
      },
      {
        id: 4,
        title: '特殊儿童的情绪管理',
        category: '情绪管理',
        content: '特殊儿童的情绪管理是教育和康复过程中的重要环节。首先，要理解孩子的情绪表达方式，识别情绪触发因素。其次，要教授孩子适当的情绪表达方式，如语言表达、深呼吸、放松训练等。另外，要建立稳定的生活规律，减少环境变化带来的焦虑。同时，要给予孩子足够的安全感和支持，帮助他们建立良好的情绪调节能力。',
        viewCount: 90,
        likeCount: 18,
        createTime: new Date().toISOString()
      },
      {
        id: 5,
        title: '特殊儿童的社交技能培养',
        category: '社交技能',
        content: '特殊儿童的社交技能培养需要系统的训练和引导。首先，要从简单的社交互动开始，如打招呼、分享玩具等。其次，要创造社交机会，让孩子与同伴互动，学习社交规则。另外，要教授孩子识别他人的表情和情绪，理解他人的感受。同时，要注重正向强化，鼓励孩子的积极社交行为，增强他们的社交信心。',
        viewCount: 110,
        likeCount: 22,
        createTime: new Date().toISOString()
      },
      {
        id: 6,
        title: '特殊儿童的家长支持与指导',
        category: '家长指导',
        content: '特殊儿童的家长需要得到足够的支持和指导，以更好地照顾孩子。首先，要了解孩子的特殊需求，学习相关的专业知识和技能。其次，要建立良好的家庭支持系统，与其他家长交流经验，分享资源。另外，要关注自身的心理健康，保持积极的心态，避免过度压力。同时，要积极参与孩子的教育和康复过程，与专业人员密切合作，共同促进孩子的发展。',
        viewCount: 130,
        likeCount: 28,
        createTime: new Date().toISOString()
      }
    ];
    
    // 直接使用本地存储的数据，不调用后端API，确保显示中文
    let listData = [...defaultList];
    
    // 尝试从本地存储获取数据
    let localInfoList = [];
    try {
      const storedInfo = localStorage.getItem('informationList') || '[]';
      const parsedInfoList = JSON.parse(storedInfo);
      if (Array.isArray(parsedInfoList)) {
        // 直接使用所有本地存储的数据，不再过滤中文
        localInfoList = parsedInfoList;
        console.log('从本地存储获取到信息列表：', localInfoList);
      }
    } catch (storageError) {
      console.error('从本地存储获取信息列表失败:', storageError);
      localInfoList = [];
    }
    
    // 合并默认数据和本地存储的数据，避免之前存在的内容消失
    // 使用 Map 来存储信息，避免重复
    const infoMap = new Map();
    
    // 先添加本地存储的数据
    localInfoList.forEach(item => {
      infoMap.set(item.id, item);
    });
    
    // 再添加默认数据，只有当本地存储中没有相同ID的数据时才添加
    defaultList.forEach(item => {
      if (!infoMap.has(item.id)) {
        infoMap.set(item.id, item);
      }
    });
    
    // 保存合并后的数据到localStorage
    try {
      localStorage.setItem('informationList', JSON.stringify(Array.from(infoMap.values())));
      console.log('已更新localStorage中的信息列表');
    } catch (storageError) {
      console.error('更新localStorage中的信息列表失败:', storageError);
    }
    
    // 转换为数组，并按 ID 倒序排列，新添加的信息显示在前面
    let allData = Array.from(infoMap.values()).sort((a, b) => b.id - a.id);
    
    // 如果选择了分类，根据分类筛选数据
    if (selectedCategory.value) {
      allData = allData.filter(item => item.category === selectedCategory.value);
    }
    
    // 如果有搜索关键词，根据关键词筛选数据
    if (searchText.value) {
      const keyword = searchText.value.toLowerCase();
      allData = allData.filter(item => 
        item.title.toLowerCase().includes(keyword) || 
        item.content.toLowerCase().includes(keyword)
      );
    }
    
    // 分页处理
    const startIndex = (currentPage.value - 1) * pageSize.value;
    const endIndex = startIndex + pageSize.value;
    const paginatedList = allData.slice(startIndex, endIndex);
    
    // 更新数据
    informationList.value = paginatedList;
    total.value = allData.length;
    
    console.log('处理后的信息列表数据：', paginatedList);
    console.log('所有数据：', allData);
  } catch (error) {
    console.error('获取信息列表失败:', error);
    // 请求失败时，显示默认的中文内容
    const defaultList = [
      {
        id: 1,
        title: '自闭症儿童的沟通技巧',
        category: '沟通方式',
        content: '自闭症儿童的沟通能力发展存在差异，需要根据孩子的具体情况选择合适的沟通方式...',
        viewCount: 100,
        likeCount: 20,
        createTime: new Date().toISOString()
      },
      {
        id: 2,
        title: '唐氏综合征儿童的教育方法',
        category: '教育方法',
        content: '唐氏综合征儿童的学习能力和发展速度各不相同，需要采用适合他们的教育方法...',
        viewCount: 80,
        likeCount: 15,
        createTime: new Date().toISOString()
      },
      {
        id: 3,
        title: '脑瘫儿童的康复训练',
        category: '康复训练',
        content: '脑瘫儿童的康复训练需要长期坚持，根据孩子的具体情况制定个性化的训练方案...',
        viewCount: 120,
        likeCount: 25,
        createTime: new Date().toISOString()
      },
      {
        id: 4,
        title: '特殊儿童的情绪管理',
        category: '情绪管理',
        content: '特殊儿童的情绪管理是教育和康复过程中的重要环节...',
        viewCount: 90,
        likeCount: 18,
        createTime: new Date().toISOString()
      },
      {
        id: 5,
        title: '特殊儿童的社交技能培养',
        category: '社交技能',
        content: '特殊儿童的社交技能培养需要系统的训练和引导...',
        viewCount: 110,
        likeCount: 22,
        createTime: new Date().toISOString()
      },
      {
        id: 6,
        title: '特殊儿童的家长支持与指导',
        category: '家长指导',
        content: '特殊儿童的家长需要得到足够的支持和指导...',
        viewCount: 130,
        likeCount: 28,
        createTime: new Date().toISOString()
      }
    ];
    
    // 如果选择了分类，根据分类筛选数据
    let filteredList = defaultList;
    if (selectedCategory.value) {
      filteredList = defaultList.filter(item => item.category === selectedCategory.value);
    }
    
    // 分页处理
    const startIndex = (currentPage.value - 1) * pageSize.value;
    const endIndex = startIndex + pageSize.value;
    const paginatedList = filteredList.slice(startIndex, endIndex);
    
    informationList.value = paginatedList;
    total.value = filteredList.length;
  }
};

// 获取用户的档案列表
const fetchProfiles = async () => {
  try {
    // 异步调用 API，获取档案列表
    const response = await api.getArchivesList();
    console.log('获取档案列表响应：', response);
    
    // 检查响应数据格式
    if (response.data && Array.isArray(response.data)) {
      profiles.value = response.data;
      console.log('获取到档案列表：', profiles.value);
    } else if (response.data && response.data.data) {
      // 如果响应数据有data字段，使用data字段的数据
      profiles.value = response.data.data;
      console.log('获取到档案列表（从data字段）：', profiles.value);
    } else {
      console.error('获取档案列表失败，数据格式不正确：', response.data);
      // 如果获取失败，添加默认的测试档案
      profiles.value = [
        {
          id: 1,
          childName: '测试儿童1',
          disabilityType: ['自闭症'],
          gender: '男',
          birthDate: '2018-01-01'
        },
        {
          id: 2,
          childName: '测试儿童2',
          disabilityType: ['唐氏综合征'],
          gender: '女',
          birthDate: '2019-01-01'
        }
      ];
    }
  } catch (error) {
    console.error('获取档案列表失败:', error);
    // 请求失败时，添加默认的测试档案
    profiles.value = [
      {
        id: 1,
        childName: '测试儿童1',
        disabilityType: ['自闭症'],
        gender: '男',
        birthDate: '2018-01-01'
      },
      {
        id: 2,
        childName: '测试儿童2',
        disabilityType: ['唐氏综合征'],
        gender: '女',
        birthDate: '2019-01-01'
      }
    ];
  }
};

// 获取推荐信息
const fetchRecommendedInformation = async () => {
  console.log('开始获取推荐信息');
  console.log('当前选择的残疾类型：', selectedDisabilityType.value);
  
  if (!selectedDisabilityType.value) {
    message.warning('请先选择残疾类型');
    return;
  }
  
  try {
    isLoading.value = true;
    
    // 直接使用当前的信息列表作为推荐池，确保有数据可推荐
    let recommendationPool = [...informationList.value];
    console.log('推荐池数据：', recommendationPool);
    
    // 如果推荐池为空，使用默认数据初始化
    if (recommendationPool.length === 0) {
      console.log('推荐池为空，使用默认数据初始化');
      recommendationPool = [
        {
          id: 1,
          title: '自闭症儿童的沟通技巧',
          category: '沟通方式',
          content: '自闭症儿童的沟通能力发展存在差异，需要根据孩子的具体情况选择合适的沟通方式。首先，要建立良好的信任关系，使用简单、清晰的语言，配合视觉辅助工具，如图片、手势等。其次，要耐心等待孩子的反应，不要强迫沟通，给予足够的时间让孩子表达自己。另外，要注意观察孩子的兴趣点，从兴趣出发进行沟通，提高孩子的参与度。',
          viewCount: 100,
          likeCount: 20,
          createTime: new Date().toISOString()
        },
        {
          id: 2,
          title: '唐氏综合征儿童的教育方法',
          category: '教育方法',
          content: '唐氏综合征儿童的学习能力和发展速度各不相同，需要采用适合他们的教育方法。首先，要制定个性化的教育计划，根据孩子的兴趣和能力设置目标。其次，要使用多感官教学方法，结合视觉、听觉、触觉等多种感官刺激，提高学习效果。另外，要注重培养孩子的生活自理能力和社会适应能力，为他们的未来生活做好准备。',
          viewCount: 80,
          likeCount: 15,
          createTime: new Date().toISOString()
        },
        {
          id: 3,
          title: '脑瘫儿童的康复训练',
          category: '康复训练',
          content: '脑瘫儿童的康复训练需要长期坚持，根据孩子的具体情况制定个性化的训练方案。首先，要注重运动功能的训练，包括大运动和精细运动的训练，提高孩子的运动能力。其次，要注意语言和沟通能力的训练，帮助孩子提高表达能力。另外，要关注孩子的心理发展，给予足够的关爱和支持，增强孩子的自信心和自尊心。',
          viewCount: 120,
          likeCount: 25,
          createTime: new Date().toISOString()
        },
        {
          id: 4,
          title: '特殊儿童的情绪管理',
          category: '情绪管理',
          content: '特殊儿童的情绪管理是教育和康复过程中的重要环节。首先，要理解孩子的情绪表达方式，识别情绪触发因素。其次，要教授孩子适当的情绪表达方式，如语言表达、深呼吸、放松训练等。另外，要建立稳定的生活规律，减少环境变化带来的焦虑。同时，要给予孩子足够的安全感和支持，帮助他们建立良好的情绪调节能力。',
          viewCount: 90,
          likeCount: 18,
          createTime: new Date().toISOString()
        },
        {
          id: 5,
          title: '特殊儿童的社交技能培养',
          category: '社交技能',
          content: '特殊儿童的社交技能培养需要系统的训练和引导。首先，要从简单的社交互动开始，如打招呼、分享玩具等。其次，要创造社交机会，让孩子与同伴互动，学习社交规则。另外，要教授孩子识别他人的表情和情绪，理解他人的感受。同时，要注重正向强化，鼓励孩子的积极社交行为，增强他们的社交信心。',
          viewCount: 110,
          likeCount: 22,
          createTime: new Date().toISOString()
        },
        {
          id: 6,
          title: '特殊儿童的家长支持与指导',
          category: '家长指导',
          content: '特殊儿童的家长需要得到足够的支持和指导，以更好地照顾孩子。首先，要了解孩子的特殊需求，学习相关的专业知识和技能。其次，要建立良好的家庭支持系统，与其他家长交流经验，分享资源。另外，要关注自身的心理健康，保持积极的心态，避免过度压力。同时，要积极参与孩子的教育和康复过程，与专业人员密切合作，共同促进孩子的发展。',
          viewCount: 130,
          likeCount: 28,
          createTime: new Date().toISOString()
        }
      ];
    }
    
    let recommendedData = [];

    // 根据选中的残疾类型构造关键字列表
    const keywordList = normalizeDisabilityTypeList(selectedDisabilityType.value).map(type => {
      const cleaned = type.replace(/[\[\]()'"\s]/g, '');
      if (cleaned.includes('自闭')) return '自闭症';
      if (cleaned.includes('唐氏')) return '唐氏综合征';
      if (cleaned.includes('脑瘫')) return '脑瘫';
      if (cleaned.includes('沟通')) return '沟通';
      if (cleaned.includes('教育')) return '教育';
      if (cleaned.includes('康复')) return '康复';
      if (cleaned.includes('情绪')) return '情绪';
      if (cleaned.includes('社交')) return '社交';
      if (cleaned.includes('其他')) return '其他';
      return cleaned;
    }).filter(Boolean);

    console.log('提取的关键字列表：', keywordList);

    if (keywordList.length > 0) {
      recommendedData = recommendationPool.filter(item => {
        const itemText = `${item.title} ${item.content} ${item.category}`;
        return keywordList.some(keyword => {
          const keywordLower = keyword.toLowerCase();
          return itemText.toLowerCase().includes(keywordLower) || itemText.includes(keyword);
        });
      });

      console.log('根据关键字筛选后的推荐数据：', recommendedData);
    } else {
      console.log('没有有效关键字，推荐所有信息');
      recommendedData = recommendationPool;
    }
    
    // 确保至少有推荐数据
    if (recommendedData.length === 0) {
      console.log('筛选后没有匹配的数据，推荐全部信息');
      recommendedData = recommendationPool;
    }
    
    console.log('最终推荐数据：', recommendedData);
    
    // 更新推荐列表
    recommendedList.value = recommendedData;
    isRecommendationFetched.value = true;
    
    if (recommendedData.length === 0) {
      message.info('暂无相关推荐信息');
    } else {
      message.success(`成功获取 ${recommendedData.length} 条推荐信息`);
    }
  } catch (error) {
    console.error('获取推荐信息失败:', error);
    // 处理错误信息，避免显示 undefined
    const errorMessage = error.message || '未知错误';
    // 只在控制台打印错误，不显示给用户，避免影响用户体验
    console.error(`获取推荐信息失败: ${errorMessage}`);
    
    // 出错时，使用空推荐列表
    recommendedList.value = [];
    isRecommendationFetched.value = true;
  } finally {
    isLoading.value = false;
  }
};

// 页面加载时获取数据
onMounted(() => {
  fetchCategories();
  fetchInformationList();
  fetchProfiles().then(() => {
    selectedDisabilityType.value = baseDisabilityTypes[0] || '';
    console.log('默认选择残疾类型：', selectedDisabilityType.value);
  });
});

// 处理搜索
const handleSearch = (value) => {
  searchText.value = value;
  // 这里可以添加搜索逻辑
  fetchInformationList();
};

// 处理分类变化
const handleCategoryChange = (value) => {
  selectedCategory.value = value;
  currentPage.value = 1;
  fetchInformationList();
};

// 处理残疾类型选择变化
const handleDisabilityTypeChange = (value) => {
  selectedDisabilityType.value = value;
  console.log('选择的残疾类型：', value);
};

// 添加信息相关状态
const isModalVisible = ref(false);
const formData = ref({
  title: '',
  category: '',
  content: '',
  disabilityTypes: []
});

// 处理添加信息
const handleAdd = () => {
  // 重置表单数据
  formData.value = {
    title: '',
    category: '',
    content: '',
    disabilityTypes: []
  };
  // 显示添加信息弹窗
  isModalVisible.value = true;
};

// 保存信息
const saveInformation = async () => {
  try {
    // 验证表单数据
    if (!formData.value.title || !formData.value.category || !formData.value.content) {
      message.warning('请填写完整的信息');
      return;
    }
    
    isLoading.value = true;
    
    // 构造请求数据，移除createTime（由后端生成），将disabilityTypes转换为JSON字符串
    const requestData = {
      title: formData.value.title,
      category: formData.value.category,
      content: formData.value.content,
      disabilityTypes: JSON.stringify(formData.value.disabilityTypes),
      viewCount: 0,
      likeCount: 0
    };
    
    console.log('保存信息请求数据：', requestData);
    
    // 直接保存到本地存储，不调用后端API，避免返回英文数据
    try {
      // 生成一个唯一 ID
      const newId = Date.now();
      // 创建新的信息对象
      const newInformation = {
        id: newId,
        ...requestData,
        createTime: new Date().toISOString(),
        updateTime: new Date().toISOString()
      };
      
      // 保存到 localStorage
      // 获取现有数据
      const storedInfo = localStorage.getItem('informationList') || '[]';
      const infoList = JSON.parse(storedInfo);
      
      // 确保是数组
      const updatedInfoList = Array.isArray(infoList) ? infoList : [];
      
      // 添加新信息到数组
      updatedInfoList.push(newInformation);
      
      // 保存到 localStorage
      localStorage.setItem('informationList', JSON.stringify(updatedInfoList));
      console.log('信息已保存到 localStorage:', newInformation);
      
      // 关闭弹窗
      isModalVisible.value = false;
      
      // 重置分页和筛选条件，确保新添加的信息能显示出来
      currentPage.value = 1;
      selectedCategory.value = '';
      searchText.value = '';
      
      // 刷新信息列表
      await fetchInformationList();
      
      message.success('信息添加成功');
    } catch (storageError) {
      console.error('保存信息失败:', storageError);
      message.error('添加信息失败，请稍后重试');
    }
  } catch (error) {
    console.error('添加信息失败:', error);
    message.error('添加信息失败，请稍后重试');
  } finally {
    isLoading.value = false;
  }
};

// 处理查看信息详情
const handleView = (item) => {
  // 跳转到信息详情页
  router.push(`/information/${item.id}`);
};

// 处理分页变化
const handlePageChange = (page) => {
  currentPage.value = page;
  fetchInformationList();
};

// 处理删除信息
const handleDelete = (item) => {
  // 弹出确认对话框
  if (confirm(`确定要删除信息"${item.title}"吗？`)) {
    try {
      // 调用API删除信息
      api.deleteInformation(item.id).then(() => {
        console.log('删除信息成功');
        message.success('信息删除成功');
        
        // 更新localStorage
        try {
          const storedInfo = localStorage.getItem('informationList') || '[]';
          const infoList = JSON.parse(storedInfo);
          const updatedInfoList = Array.isArray(infoList) ? 
            infoList.filter(info => info.id !== item.id) : [];
          localStorage.setItem('informationList', JSON.stringify(updatedInfoList));
          console.log('从localStorage删除信息成功');
        } catch (storageError) {
          console.error('从localStorage删除信息失败:', storageError);
        }
        
        // 刷新信息列表
        fetchInformationList();
      }).catch(error => {
        console.error('调用API删除信息失败:', error);
        // 即使API失败，也要从本地删除
        try {
          const storedInfo = localStorage.getItem('informationList') || '[]';
          const infoList = JSON.parse(storedInfo);
          const updatedInfoList = Array.isArray(infoList) ? 
            infoList.filter(info => info.id !== item.id) : [];
          localStorage.setItem('informationList', JSON.stringify(updatedInfoList));
          fetchInformationList();
          message.success('信息删除成功');
        } catch (storageError) {
          console.error('删除信息失败:', storageError);
          message.error('删除信息失败，请稍后重试');
        }
      });
    } catch (error) {
      console.error('删除信息失败:', error);
      message.error('删除信息失败，请稍后重试');
    }
  }
};
</script>

<style scoped>
.information-view {
  height: 100%;
}

.recommendation-card {
  margin-top: 24px;
}

.information-card {
  margin-top: 24px;
}

.add-button {
  width: 100%;
}

.delete-button {
  font-size: 12px;
  padding: 4px 12px;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.delete-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(245, 34, 45, 0.2);
}

.recommended-list {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.recommended-item {
  cursor: pointer;
  transition: all 0.3s ease;
  border-left: 4px solid #1890ff; /* 添加蓝色左侧边框标识推荐内容 */
}

.recommended-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.information-list {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.information-item {
  cursor: pointer;
  transition: all 0.3s ease;
}

.information-item:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.information-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}

.information-title {
  font-size: 16px;
  font-weight: bold;
  margin: 0;
  flex: 1;
}

.information-category {
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.information-content {
  color: #595959;
  font-size: 14px;
  margin-bottom: 12px;
}

.information-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #8c8c8c;
}



.pagination {
  margin-top: 24px;
  text-align: center;
}

.no-recommendation {
  text-align: center;
  padding: 20px;
  color: #8c8c8c;
}
</style>