<template>
  <div class="simulation-detail-view">
    <a-spin :spinning="loading">
      <div v-if="scenario" class="simulation-container">
        <a-card title="情景模拟" class="scenario-card">
          <div class="scenario-header">
            <h3 class="scenario-title">{{ scenario.title }}</h3>
            <span class="scenario-type">{{ scenario.type }}</span>
          </div>
          <div class="scenario-description">
            <p>{{ scenario.description }}</p>
          </div>
          
          <div v-if="!answerSubmitted" class="scenario-options">
            <h4>请选择正确的应对方式：</h4>
            <a-radio-group v-model:value="selectedOption" class="option-group">
              <div v-for="(option, index) in scenario.options" :key="index" class="option-item">
                <a-radio :value="index">{{ option }}</a-radio>
              </div>
            </a-radio-group>
            
            <div class="action-buttons">
              <a-button type="primary" @click="submitAnswer" :disabled="selectedOption === null">
                提交答案
              </a-button>
              <a-button @click="goBack">
                返回列表
              </a-button>
            </div>
          </div>
          
          <div v-else class="answer-result">
            <div class="result-header">
              <h4 :class="isCorrect ? 'result-correct' : 'result-incorrect'">
                {{ isCorrect ? '回答正确！' : '回答错误！' }}
              </h4>
            </div>
            
            <div class="result-details">
              <div class="option-result" v-for="(option, index) in scenario.options" :key="index">
                <div class="option-text">
                  <span :class="getOptionClass(index)">
                    {{ index + 1 }}. {{ option }}
                  </span>
                  <a-tag v-if="index === scenario.correctAnswer" color="success">
                    正确答案
                  </a-tag>
                  <a-tag v-else-if="index === selectedOption" color="error">
                    你的答案
                  </a-tag>
                </div>
              </div>
            </div>
            
            <div class="explanation">
              <h4>解析：</h4>
              <p>{{ scenario.explanation }}</p>
            </div>
            
            <div class="best-practice" v-if="scenario.bestPractice">
              <h4>最佳实践：</h4>
              <p>{{ scenario.bestPractice }}</p>
            </div>
            
            <div class="action-buttons">
              <a-button @click="goBack">
                返回列表
              </a-button>
              <a-button type="primary" @click="restartSimulation">
                重新模拟
              </a-button>
            </div>
          </div>
        </a-card>
      </div>
      
      <div v-else-if="error && !scenario" class="error-message">
        <a-alert message="错误" description="无法加载模拟场景" type="error" show-icon />
        <a-button @click="goBack" style="margin-top: 16px;">
          返回列表
        </a-button>
      </div>
    </a-spin>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import api from '../api';

const route = useRoute();
const router = useRouter();

// 数据
const scenario = ref(null);
const loading = ref(false);
const error = ref(null);
const selectedOption = ref(null);
const answerSubmitted = ref(false);
const isCorrect = ref(false);
const currentUser = ref(null);
const userLoading = ref(false);

const parseOptions = (raw) => {
  if (Array.isArray(raw?.options)) {
    return raw.options;
  }

  if (typeof raw?.options === 'string') {
    try {
      const parsed = JSON.parse(raw.options);
      if (Array.isArray(parsed)) {
        return parsed;
      }
    } catch (e) {
      // ignore parse error and continue fallback
    }
  }

  if (Array.isArray(raw?.choices)) {
    return raw.choices.map((item) => item?.content).filter(Boolean);
  }

  return [];
};

const normalizeScenario = (raw) => {
  if (!raw || typeof raw !== 'object') {
    return null;
  }

  const scenarioId = raw.id ?? raw.scenarioId ?? raw.simulationId ?? null;
  const options = parseOptions(raw);
  const correctAnswer = Number(raw.correctAnswer ?? 0);

  // app detail endpoint may return choices with isCorrect instead of correctAnswer.
  const choiceAnswer = Array.isArray(raw?.choices)
    ? raw.choices.findIndex((choice) => choice && choice.isCorrect)
    : -1;

  return {
    ...raw,
    id: scenarioId,
    options,
    correctAnswer: choiceAnswer >= 0 ? choiceAnswer : correctAnswer
  };
};

const findLocalScenario = (scenarioId) => {
  try {
    const storedScenarios = localStorage.getItem('simulationList') || '[]';
    const scenarios = JSON.parse(storedScenarios);
    if (!Array.isArray(scenarios)) return null;
    return scenarios.find((s) =>
      String(s.id ?? s.scenarioId ?? s.simulationId) === String(scenarioId)
    );
  } catch (storageError) {
    console.error('从localStorage获取场景数据失败:', storageError);
    return null;
  }
};

const mergeLocalOptions = (baseScenario, scenarioId) => {
  const localScenario = findLocalScenario(scenarioId);
  const normalizedLocal = normalizeScenario(localScenario);
  if (!normalizedLocal || !normalizedLocal.options || normalizedLocal.options.length === 0) {
    return baseScenario;
  }
  return {
    ...baseScenario,
    options: baseScenario.options && baseScenario.options.length > 0
      ? baseScenario.options
      : normalizedLocal.options,
    correctAnswer: Number.isFinite(baseScenario.correctAnswer)
      ? baseScenario.correctAnswer
      : normalizedLocal.correctAnswer
  };
};

// 获取场景详情
const fetchScenarioDetail = async () => {
  loading.value = true;
  error.value = null;
  try {
    const scenarioId = route.params.id;
    const numericId = Number(scenarioId);
    
    // 1. 首先从localStorage获取场景数据
    const foundScenario = findLocalScenario(numericId) || findLocalScenario(scenarioId);
    
    if (foundScenario) {
      console.log('从localStorage获取场景数据成功:', foundScenario);
      const normalized = normalizeScenario(foundScenario);
      scenario.value = mergeLocalOptions(normalized, scenarioId);
    } else {
      // 2. 如果localStorage中没有，则调用API获取
      try {
        const response = await api.getScenarioDetail(scenarioId);
        const rawScenario = response?.data ?? response;
        const normalized = normalizeScenario(rawScenario);
        if (!normalized || !normalized.id) {
          throw new Error('场景数据格式不正确');
        }

        scenario.value = mergeLocalOptions(normalized, scenarioId);
      } catch (apiError) {
        console.error('API获取场景详情失败:', apiError);
        
        // 3. API失败时，使用默认测试数据
        // 默认测试数据
        const defaultScenarios = [
          {
            id: 1,
            title: '孩子突然跑开',
            description: '在公共场所，你正在陪同的特殊儿童突然挣脱你的手跑开，你应该如何应对？',
            type: '行为管理',
            imageUrl: null,
            options: [
              '立即追赶并大声呼喊孩子的名字',
              '保持冷静，评估环境安全后缓慢接近孩子',
              '打电话寻求帮助',
              '不管孩子，继续做自己的事情'
            ],
            correctAnswer: 1,
            explanation: '当孩子突然跑开时，保持冷静是最重要的，直接追赶可能会让孩子更加兴奋或害怕。应该先评估环境安全，然后缓慢接近孩子，避免引起孩子的恐慌。',
            bestPractice: '首先保持冷静，不要大声呼喊，避免引起孩子的恐慌。评估周围环境是否安全，然后缓慢、平静地接近孩子，使用温和的语气呼唤孩子的名字。如果孩子跑得较远，可寻求周围人的帮助，但不要让孩子感到被追逐。',
            createTime: new Date().toISOString(),
            updateTime: new Date().toISOString()
          },
          {
            id: 2,
            title: '孩子拒绝交流',
            description: '你尝试与特殊儿童沟通，但孩子完全不理会，甚至转身离开，你应该如何应对？',
            type: '沟通技巧',
            imageUrl: null,
            options: [
              '强迫孩子与你交流',
              '尊重孩子的空间，等待合适时机',
              '使用孩子感兴趣的玩具吸引注意力',
              '放弃沟通'
            ],
            correctAnswer: 2,
            explanation: '当孩子拒绝交流时，强迫沟通会增加孩子的抵触情绪。应该尊重孩子的感受，使用孩子感兴趣的物品或活动来建立连接。',
            bestPractice: '如果孩子拒绝交流，首先要尊重他们的空间和感受。不要强迫沟通，可以尝试使用孩子感兴趣的玩具或活动来建立连接，创造轻松的交流氛围。使用简单、清晰的语言和肢体语言，给予足够的时间让孩子适应和回应。',
            createTime: new Date().toISOString(),
            updateTime: new Date().toISOString()
          },
          {
            id: 3,
            title: '孩子发生攻击行为',
            description: '在互动过程中，孩子突然对你发起攻击（如打人、咬人），你应该如何应对？',
            type: '行为管理',
            imageUrl: null,
            options: [
              '立即制止并批评孩子',
              '推开孩子，避免受伤',
              '保持冷静，转移孩子注意力',
              '忽视孩子的行为'
            ],
            correctAnswer: 2,
            explanation: '当孩子发生攻击行为时，保持冷静很重要。立即批评或推开孩子可能会加剧孩子的情绪反应，应该通过转移注意力的方式来缓解孩子的情绪，避免强化攻击行为。',
            bestPractice: '保持冷静，不要对孩子的攻击行为做出强烈反应。可以用温和的语气说"不可以"，然后迅速转移孩子的注意力到其他活动上。事后可以和孩子一起回顾正确的行为方式，教导合适的情绪表达方式。',
            createTime: new Date().toISOString(),
            updateTime: new Date().toISOString()
          }
        ];
        
        // 根据ID查找对应的场景，如果找不到则使用第一个场景
        scenario.value = normalizeScenario(defaultScenarios.find(s => s.id === numericId) || defaultScenarios[0]);
      }
    }
  } catch (err) {
    console.error('获取场景详情失败:', err);
    
    // 最终错误处理
    error.value = '无法加载场景详情';
  } finally {
    loading.value = false;
  }
};

// 获取当前用户信息
const fetchCurrentUser = async () => {
  userLoading.value = true;
  try {
    const response = await api.getCurrentUser();
    currentUser.value = response?.data ?? response;
  } catch (err) {
    console.error('获取用户信息失败:', err);
  } finally {
    userLoading.value = false;
  }
};

// 提交答案
const submitAnswer = async () => {
  if (selectedOption.value === null || !scenario.value) return;
  
  answerSubmitted.value = true;
  isCorrect.value = selectedOption.value === scenario.value.correctAnswer;
  
  // 保存模拟记录
  try {
    if (currentUser.value && currentUser.value.id) {
      await api.createSimulationRecord({
        scenarioId: scenario.value.id,
        userId: currentUser.value.id,
        selectedOption: selectedOption.value,
        isCorrect: isCorrect.value
      });
    } else {
      console.error('无法获取用户ID，无法保存模拟记录');
    }
  } catch (err) {
    console.error('保存模拟记录失败:', err);
  }
};

// 重新模拟
const restartSimulation = () => {
  selectedOption.value = null;
  answerSubmitted.value = false;
  isCorrect.value = false;
};

// 返回列表
const goBack = () => {
  router.push('/simulation');
};

// 获取选项样式
const getOptionClass = (index) => {
  if (answerSubmitted.value) {
    if (index === scenario.value.correctAnswer) {
      return 'correct-option';
    } else if (index === selectedOption.value) {
      return 'selected-option';
    }
  }
  return '';
};

// 页面加载时获取数据
onMounted(() => {
  fetchCurrentUser();
  fetchScenarioDetail();
});
</script>

<style scoped>
.simulation-detail-view {
  padding: 24px;
  max-width: 800px;
  margin: 0 auto;
}

.simulation-container {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.scenario-card {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.scenario-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.scenario-title {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.scenario-type {
  background-color: #e6f7ff;
  color: #1890ff;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 14px;
}

.scenario-description {
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 24px;
  padding: 16px;
  background-color: #f6f6f6;
  border-radius: 8px;
}

.scenario-options {
  margin-top: 24px;
}

.option-group {
  margin-top: 16px;
}

.option-item {
  margin-bottom: 16px;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #f0f0f0;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #1890ff;
  background-color: #e6f7ff;
}

.action-buttons {
  margin-top: 32px;
  display: flex;
  gap: 16px;
  justify-content: flex-center;
}

.answer-result {
  margin-top: 24px;
}

.result-header {
  margin-bottom: 16px;
}

.result-correct {
  color: #52c41a;
}

.result-incorrect {
  color: #ff4d4f;
}

.result-details {
  margin-bottom: 24px;
}

.option-result {
  margin-bottom: 12px;
  padding: 12px;
  border-radius: 8px;
}

.option-text {
  display: flex;
  align-items: center;
  gap: 12px;
}

.correct-option {
  color: #52c41a;
  font-weight: 600;
}

.selected-option {
  color: #ff4d4f;
  font-weight: 600;
}

.explanation {
  background-color: #f6ffed;
  border: 1px solid #b7eb8f;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 24px;
}

.explanation h4 {
  margin-top: 0;
  color: #52c41a;
}

.best-practice {
  background-color: #e6f7ff;
  border: 1px solid #91d5ff;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 24px;
}

.best-practice h4 {
  margin-top: 0;
  color: #1890ff;
}

.error-message {
  text-align: center;
  padding: 48px 0;
}
</style>