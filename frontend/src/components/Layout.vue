<template>
  <div class="layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-left">
        <h1 class="logo">
          <span class="logo-icon">🤝</span>
          <span class="logo-text">特殊儿童服务志愿者</span>
        </h1>
      </div>
      <div class="header-right">
        <a-dropdown>
          <template #overlay>
            <a-menu @click="handleMenuClick" class="user-menu">
              <a-menu-item key="profile">
                <template #icon>
                  <user-outlined />
                </template>
                个人中心
              </a-menu-item>
              <a-menu-item key="settings">
                <template #icon>
                  <setting-outlined />
                </template>
                设置
              </a-menu-item>
              <a-menu-divider />
              <a-menu-item key="logout">
                <template #icon>
                  <logout-outlined />
                </template>
                退出登录
              </a-menu-item>
            </a-menu>
          </template>
          <div class="user-info" @click.stop>
            <div class="user-avatar">
              <user-outlined />
            </div>
            <span class="user-name">欢迎，志愿者</span>
            <down-outlined class="user-arrow" />
          </div>
        </a-dropdown>
      </div>
    </header>
    
    <!-- 主要内容区域 -->
    <main class="main-content">
      <!-- 左侧菜单栏 -->
      <aside class="sidebar">
        <a-menu
          mode="inline"
          :selectedKeys="selectedKeys"
          :defaultOpenKeys="defaultOpenKeys"
          @click="handleMenuClick"
          class="sidebar-menu"
        >
          <a-menu-item key="/">
            <template #icon>
              <home-outlined />
            </template>
            首页
          </a-menu-item>
          
          <a-menu-item key="/archives">
            <template #icon>
              <file-text-outlined />
            </template>
            档案管理
          </a-menu-item>
          
          <a-menu-item key="/information">
            <template #icon>
              <book-outlined />
            </template>
            信息库
          </a-menu-item>
          
          <a-menu-item key="/simulation">
            <template #icon>
              <play-circle-outlined />
            </template>
            情景模拟
          </a-menu-item>
          
          <a-menu-item key="/logs">
            <template #icon>
              <table-outlined />
            </template>
            服务日志
          </a-menu-item>
          
          <a-menu-item key="/growth-track">
            <template #icon>
              <line-chart-outlined />
            </template>
            成长轨迹
          </a-menu-item>
        </a-menu>
      </aside>
      
      <!-- 右侧内容区 -->
      <section class="content">
        <slot />
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  UserOutlined, 
  HomeOutlined, 
  FileTextOutlined, 
  BookOutlined, 
  PlayCircleOutlined, 
  TableOutlined, 
  LineChartOutlined,
  SettingOutlined,
  LogoutOutlined,
  DownOutlined
} from '@ant-design/icons-vue';
import { message } from 'ant-design-vue';

const route = useRoute();
const router = useRouter();
const selectedKeys = ref(['home']);
const defaultOpenKeys = ref([]);

// 根据当前路由设置选中的菜单
onMounted(() => {
  updateSelectedKeys();
});

watch(
  () => route.path,
  () => {
    updateSelectedKeys();
  }
);

const updateSelectedKeys = () => {
  const path = route.path;
  if (path === '/') {
    selectedKeys.value = ['home'];
  } else if (path.startsWith('/archives')) {
    selectedKeys.value = ['archives'];
  } else if (path.startsWith('/information')) {
    selectedKeys.value = ['information'];
  } else if (path.startsWith('/simulation')) {
    selectedKeys.value = ['simulation'];
  } else if (path.startsWith('/logs')) {
    selectedKeys.value = ['logs'];
  } else if (path.startsWith('/growth-track')) {
    selectedKeys.value = ['growth-track'];
  } else if (path.startsWith('/profile')) {
    selectedKeys.value = ['profile'];
  } else if (path.startsWith('/settings')) {
    selectedKeys.value = ['settings'];
  }
};

const handleSelect = (selectedKey) => {
  selectedKeys.value = [selectedKey];
};

// 处理菜单点击事件
const handleMenuClick = (e) => {
  const key = e.key;
  // 处理左侧菜单点击
  if (key.startsWith('/')) {
    // 跳转到对应路径
    router.push(key);
  } 
  // 处理顶部导航栏菜单点击
  else if (key === 'profile') {
    // 跳转到个人中心
    router.push('/profile');
  } else if (key === 'settings') {
    // 跳转到设置页面
    router.push('/settings');
  } else if (key === 'logout') {
    // 退出登录逻辑
    localStorage.removeItem('token');
    localStorage.removeItem('userInfo');
    message.success('退出登录成功');
    // 跳转到登录页
    router.push('/login');
  }
};
</script>

<style scoped>
.layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 72px;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  color: #333;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  z-index: 100;
  border-radius: 0 0 20px 20px;
  margin: 0 20px;
  margin-top: 20px;
  transition: all 0.3s ease;
}

.header:hover {
  box-shadow: 0 4px 30px rgba(0, 0, 0, 0.12);
  transform: translateY(-1px);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 22px;
  margin: 0;
  font-weight: 600;
  color: #667eea;
  letter-spacing: -0.5px;
}

.logo-icon {
  font-size: 28px;
  animation: pulse 2s infinite;
}

.logo-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(102, 126, 234, 0.1);
}

.user-info:hover {
  background: rgba(102, 126, 234, 0.2);
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 18px;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

.user-arrow {
  font-size: 12px;
  color: #666;
  transition: transform 0.3s ease;
}

.user-info:hover .user-arrow {
  transform: rotate(180deg);
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
  margin: 20px;
  gap: 20px;
}

.sidebar {
  width: 220px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow-y: auto;
  transition: all 0.3s ease;
}

.sidebar:hover {
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
}

.sidebar-menu {
  height: 100%;
  background: transparent;
  color: #333;
  border-right: none;
}

.sidebar-menu :deep(.ant-menu-item) {
  color: #666;
  height: 56px;
  line-height: 56px;
  margin: 8px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.ant-menu-item:hover) {
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  transform: translateX(4px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.sidebar-menu :deep(.ant-menu-item-selected) {
  color: white;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.sidebar-menu :deep(.ant-menu-item-selected:hover) {
  transform: translateX(4px);
}

.sidebar-menu :deep(.ant-menu-item a) {
  color: inherit;
  font-weight: 500;
  font-size: 14px;
}

.sidebar-menu :deep(.ant-menu-item-icon) {
  font-size: 18px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.ant-menu-item-selected .ant-menu-item-icon) {
  transform: scale(1.1);
}

.content {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.content:hover {
  box-shadow: 0 6px 30px rgba(0, 0, 0, 0.12);
}

/* 用户菜单样式 */
.user-menu :deep(.ant-menu-item) {
  margin: 0;
  border-radius: 0;
  height: 44px;
  line-height: 44px;
}

.user-menu :deep(.ant-menu-item:hover) {
  background: rgba(102, 126, 234, 0.1);
  transform: none;
  box-shadow: none;
}

/* 滚动条样式 */
.sidebar::-webkit-scrollbar,
.content::-webkit-scrollbar {
  width: 6px;
}

.sidebar::-webkit-scrollbar-track,
.content::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.02);
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-thumb,
.content::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.5);
  border-radius: 3px;
  transition: all 0.3s ease;
}

.sidebar::-webkit-scrollbar-thumb:hover,
.content::-webkit-scrollbar-thumb:hover {
  background: rgba(102, 126, 234, 0.8);
}

/* 动画效果 */
@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.1);
  }
}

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
  .header {
    margin: 10px;
    margin-top: 10px;
    padding: 0 16px;
    height: 64px;
  }
  
  .logo {
    font-size: 18px;
  }
  
  .logo-icon {
    font-size: 22px;
  }
  
  .user-name {
    display: none;
  }
  
  .sidebar {
    width: 180px;
  }
  
  .main-content {
    margin: 10px;
    gap: 10px;
  }
  
  .content {
    padding: 16px;
  }
}
</style>