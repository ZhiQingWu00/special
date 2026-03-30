import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { requiresAuth: false, layout: false }
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { requiresAuth: false, layout: false }
    },
    {
      path: '/',
      name: 'home',
      component: () => import('../views/HomeView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/archives',
      name: 'archives',
      component: () => import('../views/ArchivesView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/archives/:id',
      name: 'archive-detail',
      component: () => import('../views/ArchiveDetailView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/archives/create',
      name: 'archive-create',
      component: () => import('../views/ArchiveEditView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/archives/edit/:id',
      name: 'archive-edit',
      component: () => import('../views/ArchiveEditView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/information',
      name: 'information',
      component: () => import('../views/InformationView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/information/:id',
      name: 'information-detail',
      component: () => import('../views/InformationDetailView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/simulation',
      name: 'simulation',
      component: () => import('../views/SimulationView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/simulation/create',
      name: 'simulation-create',
      component: () => import('../views/SimulationEditView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/simulation/edit/:id',
      name: 'simulation-edit',
      component: () => import('../views/SimulationEditView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/simulation/:id',
      name: 'simulation-detail',
      component: () => import('../views/SimulationDetailView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/logs',
      name: 'logs',
      component: () => import('../views/LogsView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/logs/create',
      name: 'logs-create',
      component: () => import('../views/LogsCreateView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/logs/:id',
      name: 'logs-detail',
      component: () => import('../views/LogsDetailView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/logs/edit/:id',
      name: 'logs-edit',
      component: () => import('../views/LogsEditView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/profile',
      name: 'Profile',
      component: () => import('../views/ProfileView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/growth-track',
      name: 'GrowthTrack',
      component: () => import('../views/GrowthTrackView.vue'),
      meta: { requiresAuth: true, layout: true }
    },
    {
      path: '/settings',
      name: 'Settings',
      component: () => import('../views/SettingsView.vue'),
      meta: { requiresAuth: true, layout: true }
    }
  ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  const adminRoles = ['SUPER_ADMIN', 'OPS_ADMIN', 'EDITOR', 'ADMIN']

  let userInfo = null
  try {
    userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
  } catch (e) {
    userInfo = null
  }

  const roles = Array.isArray(userInfo?.roles) ? userInfo.roles : []
  const hasAdminRole = roles.some(role => adminRoles.includes(String(role).toUpperCase()))

  const forceLogoutToLogin = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    next('/login')
  }

  if (requiresAuth && !token) {
    // 需要认证但没有token，重定向到登录页
    next('/login')
  } else if (requiresAuth && token && !hasAdminRole) {
    // 仅后台角色可访问网页端
    forceLogoutToLogin()
  } else if ((to.path === '/login' || to.path === '/register') && token) {
    // 已登录用户如果是后台角色则回首页，否则清理并回登录
    if (hasAdminRole) {
      next('/')
    } else {
      forceLogoutToLogin()
    }
  } else {
    // 其他情况正常跳转
    next()
  }
})

export default router

