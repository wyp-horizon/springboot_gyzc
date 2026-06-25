import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/index.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/project',
    name: 'ProjectList',
    component: () => import('@/views/project/list.vue'),
    meta: { title: '众筹项目' }
  },
  {
    path: '/project/create',
    name: 'ProjectCreate',
    component: () => import('@/views/project/create.vue'),
    meta: { title: '发起众筹' }
  },
  {
    path: '/project/edit/:id',
    name: 'ProjectEdit',
    component: () => import('@/views/project/edit.vue'),
    meta: { title: '编辑项目' }
  },
  {
    path: '/project/:id',
    name: 'ProjectDetail',
    component: () => import('@/views/project/detail.vue'),
    meta: { title: '项目详情' }
  },
  {
    path: '/donation',
    name: 'Donation',
    component: () => import('@/views/donation/index.vue'),
    meta: { title: '旧物捐赠' }
  },
  {
    path: '/donation/donate',
    name: 'DonateForm',
    component: () => import('@/views/donation/donate.vue'),
    meta: { title: '我要捐赠' }
  },
  {
    path: '/donation/:id',
    name: 'DonationDetail',
    component: () => import('@/views/donation/detail.vue'),
    meta: { title: '需求详情' }
  },
  {
    path: '/notification',
    name: 'Notification',
    component: () => import('@/views/notification/index.vue'),
    meta: { title: '消息通知' }
  },
  {
    path: '/notice/:id',
    name: 'NoticeDetail',
    component: () => import('@/views/notice/detail.vue'),
    meta: { title: '公告详情' }
  },
  {
    path: '/about',
    name: 'About',
    component: () => import('@/views/about/index.vue'),
    meta: { title: '关于我们' }
  },
  {
    path: '/contact',
    name: 'Contact',
    component: () => import('@/views/contact/index.vue'),
    meta: { title: '联系客服' }
  },
  {
    path: '/rules',
    name: 'Rules',
    component: () => import('@/views/rules/index.vue'),
    meta: { title: '平台规则' }
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('@/views/user/index.vue'),
    meta: { title: '个人中心' }
  },
  {
    path: '/user/verify',
    name: 'UserVerify',
    component: () => import('@/views/user/verify.vue'),
    meta: { title: '实名认证' }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/chat/index.vue'),
    meta: { title: 'AI客服' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 公益众筹平台` : '公益众筹平台'
  next()
})

export default router
