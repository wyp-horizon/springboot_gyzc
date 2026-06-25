import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/views/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据大盘', requiresAuth: true, roles: [1, 2, 3] }
      },
      {
        path: 'system/banner',
        name: 'Banner',
        component: () => import('@/views/system/banner.vue'),
        meta: { title: '轮播图管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'system/ad',
        name: 'Ad',
        component: () => import('@/views/system/ad.vue'),
        meta: { title: '广告管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'system/notice',
        name: 'Notice',
        component: () => import('@/views/system/notice.vue'),
        meta: { title: '公告管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'system/admin',
        name: 'Admin',
        component: () => import('@/views/system/admin.vue'),
        meta: { title: '管理员管理', requiresAuth: true, roles: [1] }
      },

      {
        path: 'system/config',
        name: 'Config',
        component: () => import('@/views/system/config.vue'),
        meta: { title: '系统配置', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'user/index',
        name: 'User',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'user/verify',
        name: 'Verify',
        component: () => import('@/views/user/verify.vue'),
        meta: { title: '实名认证审核', requiresAuth: true, roles: [1, 2, 3] }
      },
      {
        path: 'crowd/project',
        name: 'Project',
        component: () => import('@/views/crowd/project.vue'),
        meta: { title: '众筹项目管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'crowd/audit',
        name: 'Audit',
        component: () => import('@/views/crowd/audit.vue'),
        meta: { title: '众筹项目审核', requiresAuth: true, roles: [1, 2, 3] }
      },
      {
        path: 'crowd/withdraw',
        name: 'Withdraw',
        component: () => import('@/views/crowd/withdraw.vue'),
        meta: { title: '提现审核', requiresAuth: true, roles: [1, 2, 3] }
      },
      {
        path: 'crowd/extension',
        name: 'Extension',
        component: () => import('@/views/crowd/extension.vue'),
        meta: { title: '项目延期审核', requiresAuth: true, roles: [1, 2, 3] }
      },
      {
        path: 'donation/index',
        name: 'Donation',
        component: () => import('@/views/donation/index.vue'),
        meta: { title: '旧物捐赠管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'donation/demand',
        name: 'Demand',
        component: () => import('@/views/donation/demand.vue'),
        meta: { title: '捐赠需求管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'notification/index',
        name: 'NotificationManage',
        component: () => import('@/views/notification/index.vue'),
        meta: { title: '消息通知管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'ai/chat',
        name: 'AiChat',
        component: () => import('@/views/ai/chat.vue'),
        meta: { title: 'AI客服对话', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'ai/knowledge',
        name: 'AiKnowledge',
        component: () => import('@/views/ai/knowledge.vue'),
        meta: { title: '知识库管理', requiresAuth: true, roles: [1, 2] }
      },
      {
        path: 'ai/stats',
        name: 'AiStats',
        component: () => import('@/views/ai/stats.vue'),
        meta: { title: 'AI数据统计', requiresAuth: true, roles: [1, 2] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 公益平台管理后台` : '公益平台管理后台'
  
  const token = localStorage.getItem('token')
  const userStore = useUserStore()
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !token) {
    next('/login')
    return
  }
  
  // 如果已登录且访问登录页，跳转到首页
  if (to.path === '/login' && token) {
    next('/dashboard')
    return
  }
  
  // 检查页面权限
  if (to.meta.requiresAuth && token) {
    if (!userStore.userInfo) {
      userStore.initUserInfo()
    }
    
    // 检查角色权限
    if (to.meta.roles) {
      const role = userStore.getRoleType()
      if (!to.meta.roles.includes(role)) {
        next('/dashboard')
        return
      }
    }
  }
  
  next()
})

export default router
