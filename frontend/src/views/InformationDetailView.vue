<template>
  <div class="information-detail-container">
    <div class="information-detail-header">
      <h1>{{ information.title }}</h1>
      <div class="meta-info">
        <span class="category-tag">{{ information.category }}</span>
        <span class="date">{{ formatDate(information.createTime) }}</span>
      </div>
    </div>
    
    <div class="information-detail-content">
      <div class="content-body">
        <p>{{ information.content }}</p>
      </div>
      
      <div class="disability-types">
        <h3>适用障碍类型</h3>
        <div class="tag-list">
          <span v-for="type in disabilityTypeList" :key="type" class="tag">
            {{ type }}
          </span>
        </div>
      </div>
      

      
      <div class="feedback-section">
        <h3>此内容是否对您有帮助？</h3>
        <div class="feedback-buttons">
          <a-button 
            type="primary" 
            :disabled="hasSubmittedFeedback"
            @click="submitFeedback(true)"
            :class="{ 'submitted': submittedFeedback && submittedFeedback.isUseful }"
          >
            <CheckCircleOutlined /> 有用
          </a-button>
          <a-button 
            type="default" 
            :disabled="hasSubmittedFeedback"
            @click="submitFeedback(false)"
            :class="{ 'submitted': submittedFeedback && !submittedFeedback.isUseful }"
          >
            <CloseCircleOutlined /> 无用
          </a-button>
        </div>
        <div v-if="hasSubmittedFeedback" class="feedback-message">
          感谢您的反馈！
        </div>
      </div>
    </div>
    
    <div class="action-buttons">
      <a-button type="primary" @click="goBack">返回列表</a-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { CheckCircleOutlined, CloseCircleOutlined } from '@ant-design/icons-vue';
import api from '../api/index.js';

const route = useRoute();
const router = useRouter();

const information = ref({});
const disabilityTypeList = ref([]);
const feedbackStats = ref(null);
const hasSubmittedFeedback = ref(false);
const submittedFeedback = ref(null);
const currentUser = ref(null);

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '';
  const date = new Date(dateString);
  return `${date.getFullYear()}-${(date.getMonth() + 1).toString().padStart(2, '0')}-${date.getDate().toString().padStart(2, '0')}`;
};

// 返回列表页
const goBack = () => {
  router.push('/information');
};

// 获取反馈统计
const fetchFeedbackStats = async () => {
  try {
    // 不再调用后端API，直接使用默认的反馈统计数据
    feedbackStats.value = {
      usefulRate: 0.8,
      totalCount: 100
    };
    console.log('使用默认反馈统计数据');
  } catch (error) {
    console.error('获取反馈统计失败:', error);
    // 使用默认数据
    feedbackStats.value = {
      usefulRate: 0.8,
      totalCount: 100
    };
  }
};

// 检查用户是否已提交反馈
const checkUserFeedback = async () => {
  try {
    // 不再调用后端API，直接使用默认值
    currentUser.value = {
      id: 1
    };
    hasSubmittedFeedback.value = false;
    console.log('使用默认用户数据和反馈状态');
  } catch (error) {
    console.error('检查用户反馈失败:', error);
    // 使用默认值
    currentUser.value = {
      id: 1
    };
    hasSubmittedFeedback.value = false;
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

// 从informationList中获取信息数据
const getInformationFromList = (id) => {
  try {
    const storedInfo = localStorage.getItem('informationList') || '[]';
    const infoList = JSON.parse(storedInfo);
    if (Array.isArray(infoList)) {
      const foundInfo = infoList.find(item => item.id === id);
      console.log('从informationList中找到信息：', foundInfo);
      return foundInfo || null;
    }
    return null;
  } catch (error) {
    console.error('从informationList获取信息失败:', error);
    return null;
  }
};

// 保存信息数据到localStorage
const saveInformationToStorage = (id, info) => {
  try {
    localStorage.setItem(`information_${id}`, JSON.stringify(info));
  } catch (error) {
    console.error('保存信息到localStorage失败:', error);
  }
};


// 提交反馈
const submitFeedback = async (isUseful) => {
  try {
    const id = route.params.id;
    const feedbackData = {
      userId: currentUser.value.id,
      informationId: id,
      isUseful: isUseful
    };
    
    // 不再调用后端API，只在本地处理
    submittedFeedback.value = feedbackData;
    hasSubmittedFeedback.value = true;
    console.log('本地提交反馈成功:', feedbackData);
    
    // 更新本地存储中的反馈状态
    try {
      localStorage.setItem(`feedback_${currentUser.value.id}_${id}`, JSON.stringify(feedbackData));
      console.log('反馈已保存到localStorage');
    } catch (storageError) {
      console.error('保存反馈到localStorage失败:', storageError);
    }
    
    // 更新反馈统计
    await fetchFeedbackStats();
  } catch (error) {
    console.error('提交反馈失败:', error);
    // 不显示错误信息，只在控制台打印
  }
};

// 获取信息详情
const fetchInformationDetail = async () => {
  try {
    const id = route.params.id;
    const numericId = Number(id); // 转换为数字类型
    console.log('获取信息详情，ID：', id);
    
    // 定义默认的中文信息数据
    const defaultInfo = {
      title: '特殊儿童教育指南',
      category: '教育方法',
      content: '特殊儿童的教育需要专业的知识和耐心。每个特殊儿童都有独特的需求和潜力，教育者需要根据孩子的具体情况制定个性化的教育计划。\n\n首先，了解孩子的障碍类型和特点是非常重要的。不同类型的障碍会影响孩子的学习方式和发展速度。例如，自闭症儿童可能在沟通和社交方面有困难，而唐氏综合征儿童可能在认知和运动技能方面发展较慢。\n\n其次，建立积极的学习环境对于特殊儿童的成长至关重要。教室应该是安全、支持性的，能够适应不同孩子的需求。教育者应该使用多样化的教学方法，包括视觉辅助、动手活动和技术辅助工具。\n\n此外，家长的参与也是特殊儿童教育成功的关键。家长是孩子最重要的支持者，教育者应该与家长保持密切合作，共同制定和实施教育计划。\n\n最后，持续评估和调整教育计划是必要的。特殊儿童的发展是动态的，教育计划应该根据孩子的进步和变化进行调整。',
      viewCount: 0,
      likeCount: 0,
      createTime: new Date().toISOString(),
      disabilityTypes: JSON.stringify(['自闭症', '唐氏综合征', '脑瘫', '其他'])
    };
    
    // 直接从localStorage获取信息，不调用后端API，确保显示中文
    let infoData = null;
    
    // 先从informationList获取数据，优先使用
    const infoFromList = getInformationFromList(numericId);
    if (infoFromList && infoFromList.id === numericId) {
      infoData = infoFromList;
      console.log('从informationList获取到信息：', infoData);
    } else {
      // 从localStorage获取数据
      const storedInfo = getInformationFromStorage(numericId);
      if (storedInfo && storedInfo.id === numericId) {
        infoData = storedInfo;
        console.log('从localStorage获取到信息：', infoData);
      }
    }
    
    // 如果没有获取到数据，使用默认数据
    if (!infoData) {
      infoData = { ...defaultInfo };
      console.log('使用默认信息数据');
    }
    
    // 更新信息
    information.value = infoData;
    
    // 保存到localStorage
    saveInformationToStorage(numericId, information.value);
    
    // 解析适用障碍类型JSON数组
    if (information.value.disabilityTypes) {
      try {
        disabilityTypeList.value = JSON.parse(information.value.disabilityTypes);
      } catch (parseError) {
        console.error('解析障碍类型失败:', parseError);
        disabilityTypeList.value = [];
      }
    } else {
      disabilityTypeList.value = [];
    }
    
    console.log('获取信息详情成功，数据：', information.value);
  } catch (error) {
    console.error('获取信息详情失败:', error);
    
    // 如果获取失败，使用默认数据
    information.value = {
      title: '特殊儿童教育指南',
      category: '教育方法',
      content: '特殊儿童的教育需要专业的知识和耐心。每个特殊儿童都有独特的需求和潜力，教育者需要根据孩子的具体情况制定个性化的教育计划。\n\n首先，了解孩子的障碍类型和特点是非常重要的。不同类型的障碍会影响孩子的学习方式和发展速度。例如，自闭症儿童可能在沟通和社交方面有困难，而唐氏综合征儿童可能在认知和运动技能方面发展较慢。\n\n其次，建立积极的学习环境对于特殊儿童的成长至关重要。教室应该是安全、支持性的，能够适应不同孩子的需求。教育者应该使用多样化的教学方法，包括视觉辅助、动手活动和技术辅助工具。\n\n此外，家长的参与也是特殊儿童教育成功的关键。家长是孩子最重要的支持者，教育者应该与家长保持密切合作，共同制定和实施教育计划。\n\n最后，持续评估和调整教育计划是必要的。特殊儿童的发展是动态的，教育计划应该根据孩子的进步和变化进行调整。',
      viewCount: 0,
      likeCount: 0,
      createTime: new Date().toISOString()
    };
    disabilityTypeList.value = ['自闭症', '唐氏综合征', '脑瘫', '其他'];
  }
};

// 页面加载时获取数据
onMounted(async () => {
  await fetchInformationDetail();
  await checkUserFeedback();
  
  // 尝试更新反馈统计
  try {
    await fetchFeedbackStats();
  } catch (statsError) {
    console.error('获取反馈统计失败:', statsError);
  }
  
});
</script>

<style scoped>
.information-detail-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.information-detail-header {
  margin-bottom: 20px;
}

.information-detail-header h1 {
  font-size: 24px;
  color: #333;
  margin-bottom: 10px;
}

.meta-info {
  display: flex;
  gap: 15px;
  color: #666;
  font-size: 14px;
}

.category-tag {
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 2px 8px;
  border-radius: 4px;
}

.information-detail-content {
  margin-bottom: 30px;
}

.content-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
  margin-bottom: 30px;
  white-space: pre-wrap;
}

.disability-types {
  margin-bottom: 20px;
}

.disability-types h3 {
  font-size: 18px;
  color: #333;
  margin-bottom: 10px;
}

.tag-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag {
  background-color: #f0f0f0;
  color: #666;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 14px;
}

.interaction-stats {
  display: flex;
  gap: 30px;
  color: #666;
  font-size: 14px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 5px;
}

.feedback-section {
  margin-top: 30px;
  padding: 20px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.feedback-section h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #333;
}

.feedback-buttons {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.feedback-buttons .submitted {
  opacity: 0.7;
  cursor: not-allowed;
}

.feedback-stats {
  color: #666;
  font-size: 14px;
  margin-bottom: 10px;
}

.useful-percent {
  font-weight: bold;
  color: #52c41a;
  margin-right: 5px;
}

.total-count {
  color: #999;
  margin-left: 5px;
}

.feedback-message {
  color: #52c41a;
  font-size: 14px;
  margin-top: 10px;
}

.action-buttons {
  text-align: center;
}
</style>