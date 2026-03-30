<template>
  <div class="settings-container">
    <h2>设置</h2>
    
    <a-card title="账户设置" :bordered="false" class="settings-card">
      <a-form layout="vertical">
        <a-form-item label="通知设置">
          <a-switch v-model="notificationEnabled">接收系统通知</a-switch>
        </a-form-item>
        
        <a-form-item label="消息提醒">
          <a-switch v-model="messageEnabled">接收消息提醒</a-switch>
        </a-form-item>
        
        <a-form-item label="邮件通知">
          <a-switch v-model="emailEnabled">接收邮件通知</a-switch>
        </a-form-item>
        
        <a-form-item label="语言设置">
          <a-select v-model="language">
            <a-select-option value="zh-CN">简体中文</a-select-option>
            <a-select-option value="en-US">English</a-select-option>
          </a-select>
        </a-form-item>
        
        <a-form-item label="主题设置">
          <a-select v-model="theme">
            <a-select-option value="light">浅色主题</a-select-option>
            <a-select-option value="dark">深色主题</a-select-option>
            <a-select-option value="auto">跟随系统</a-select-option>
          </a-select>
        </a-form-item>
      </a-form>
    </a-card>
    
    <a-card title="隐私设置" :bordered="false" class="settings-card">
      <a-form layout="vertical">
        <a-form-item label="个人信息可见性">
          <a-radio-group v-model="visibility">
            <a-radio value="public">公开</a-radio>
            <a-radio value="private">仅自己可见</a-radio>
            <a-radio value="friends">仅朋友可见</a-radio>
          </a-radio-group>
        </a-form-item>
        
        <a-form-item label="历史记录">
          <a-button type="default" @click="clearBrowsingHistory">清除浏览历史</a-button>
          <a-button type="default" style="margin-left: 10px" @click="clearOperationHistory">清除操作记录</a-button>
        </a-form-item>
      </a-form>
    </a-card>
    
    <a-card title="关于" :bordered="false" class="settings-card">
      <div class="about-info">
        <div class="about-item">
          <label>版本</label>
          <span>1.0.0</span>
        </div>
        <div class="about-item">
          <label>开发者</label>
          <span>agent</span>
        </div>
        <div class="about-item">
          <label>联系我们</label>
          <span>1526149848@qq.com</span>
        </div>
        <div class="about-item">
          <label>隐私政策</label>
          <a href="#" class="link">查看隐私政策</a>
        </div>
        <div class="about-item">
          <label>用户协议</label>
          <a href="#" class="link">查看用户协议</a>
        </div>
      </div>
    </a-card>
  </div>
</template>

<script>
import { ref, onMounted, watch } from 'vue'

export default {
  name: 'SettingsView',
  setup() {
    // 状态管理
    const notificationEnabled = ref(true)
    const messageEnabled = ref(true)
    const emailEnabled = ref(false)
    const language = ref('zh-CN')
    const theme = ref('light')
    const visibility = ref('public')

    // 从本地存储加载设置
    const loadSettings = () => {
      const savedSettings = localStorage.getItem('userSettings')
      if (savedSettings) {
        const settings = JSON.parse(savedSettings)
        notificationEnabled.value = settings.notificationEnabled || true
        messageEnabled.value = settings.messageEnabled || true
        emailEnabled.value = settings.emailEnabled || false
        language.value = settings.language || 'zh-CN'
        theme.value = settings.theme || 'light'
        visibility.value = settings.visibility || 'public'
      }
    }

    // 保存设置到本地存储
    const saveSettings = () => {
      const settings = {
        notificationEnabled: notificationEnabled.value,
        messageEnabled: messageEnabled.value,
        emailEnabled: emailEnabled.value,
        language: language.value,
        theme: theme.value,
        visibility: visibility.value
      }
      localStorage.setItem('userSettings', JSON.stringify(settings))
      console.log('设置已保存:', settings)
    }

    // 应用主题
    const applyTheme = (themeValue) => {
      console.log('应用主题:', themeValue)
      
      // 移除旧的主题类
      document.body.classList.remove('light-theme', 'dark-theme')
      
      // 应用新的主题类
      let finalTheme = themeValue
      
      if (themeValue === 'auto') {
        // 跟随系统主题
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches
        finalTheme = prefersDark ? 'dark' : 'light'
        document.body.classList.add(`${finalTheme}-theme`)
      } else {
        document.body.classList.add(`${themeValue}-theme`)
      }
      
      console.log('最终应用的主题:', finalTheme)
      console.log('当前body类:', document.body.classList)
    }

    // 监听主题变化
    watch(theme, (newTheme) => {
      applyTheme(newTheme)
      console.log('主题已切换为:', newTheme)
    })

    // 监听系统主题变化（当设置为跟随系统时）
    const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
    mediaQuery.addEventListener('change', () => {
      if (theme.value === 'auto') {
        applyTheme('auto')
      }
    })

    // 监听设置变化，自动保存
    watch(
      [notificationEnabled, messageEnabled, emailEnabled, language, theme, visibility],
      () => {
        saveSettings()
      },
      { deep: true }
    )

    // 清除浏览历史
    const clearBrowsingHistory = () => {
      if (confirm('确定要清除浏览历史吗？此操作不可恢复。')) {
        localStorage.removeItem('browsingHistory')
        alert('浏览历史已清除')
      }
    }

    // 清除操作记录
    const clearOperationHistory = () => {
      if (confirm('确定要清除操作记录吗？此操作不可恢复。')) {
        localStorage.removeItem('operationHistory')
        alert('操作记录已清除')
      }
    }

    // 组件挂载时加载设置
    onMounted(() => {
      loadSettings()
      // 应用主题
      applyTheme(theme.value)
    })

    return {
      notificationEnabled,
      messageEnabled,
      emailEnabled,
      language,
      theme,
      visibility,
      clearBrowsingHistory,
      clearOperationHistory
    }
  }
}
</script>

<style scoped>
.settings-container {
  max-width: 800px;
  margin: 0 auto;
}

.settings-card {
  margin-bottom: 20px;
}

.about-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.about-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.about-item label {
  font-weight: bold;
  color: #606266;
}

.about-item span {
  color: #303133;
}

.link {
  color: #409eff;
  text-decoration: none;
}

.link:hover {
  color: #66b1ff;
  text-decoration: underline;
}
/* 主题样式 */
body.light-theme {
  background-color: #f5f7fa;
  color: #303133;
}

body.dark-theme {
  background-color: #1a1a1a;
  color: #e0e0e0;
}

/* 主题切换动画 */
body {
  transition: background-color 0.3s, color 0.3s;
}
</style>
