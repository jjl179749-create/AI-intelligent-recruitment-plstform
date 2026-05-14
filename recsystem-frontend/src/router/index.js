import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false, fullScreen: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false, fullScreen: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/job/JobList.vue'),
    meta: { title: '岗位列表', requiresAuth: false }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
  {
    path: '/change-password',
    name: 'ChangePassword',
    component: () => import('@/views/ChangePassword.vue'),
    meta: { title: '修改密码', requiresAuth: true }
  },
  {
    path: '/profile-manage',
    name: 'ProfileManage',
    component: () => import('@/views/ProfileManage.vue'),
    meta: { title: '档案管理', requiresAuth: true }
  },
  {
    path: '/jobs',
    name: 'JobList',
    component: () => import('@/views/job/JobList.vue'),
    meta: { title: '岗位列表', requiresAuth: false }
  },
  {
    path: '/job/:id',
    name: 'JobDetail',
    component: () => import('@/views/job/JobDetail.vue'),
    meta: { title: '岗位详情', requiresAuth: false }
  },
  {
    path: '/job-manage',
    name: 'JobManage',
    component: () => import('@/views/job/JobManage.vue'),
    meta: { title: '岗位管理', requiresAuth: true }
  },
  // 简历模块路由
  {
    path: '/resume/list',
    name: 'ResumeList',
    component: () => import('@/views/resume/ResumeList.vue'),
    meta: { title: '我的简历', requiresAuth: true }
  },
  {
    path: '/resume/edit/:id?',
    name: 'ResumeEdit',
    component: () => import('@/views/resume/ResumeEdit.vue'),
    meta: { title: '编辑简历', requiresAuth: true }
  },
  {
    path: '/resume/detail/:id',
    name: 'ResumeDetail',
    component: () => import('@/views/resume/ResumeDetail.vue'),
    meta: { title: '简历详情', requiresAuth: true }
  },
  // 投递模块路由
  {
    path: '/application/list',
    name: 'ApplicationList',
    component: () => import('@/views/application/ApplicationList.vue'),
    meta: { title: '我的投递', requiresAuth: true }
  },
  {
    path: '/application/hr-manage',
    name: 'HrApplicationManage',
    component: () => import('@/views/application/HrApplicationManage.vue'),
    meta: { title: '投递管理', requiresAuth: true }
  },
  {
    path: '/application/:id',
    name: 'ApplicationDetail',
    component: () => import('@/views/application/ApplicationDetail.vue'),
    meta: { title: '投递详情', requiresAuth: true }
  },
  // AI模块路由
  {
    path: '/ai/parse',
    name: 'ResumeParse',
    component: () => import('@/views/ai/ResumeParse.vue'),
    meta: { title: 'AI简历解析', requiresAuth: true }
  },
  {
    path: '/ai/match',
    name: 'MatchAnalysis',
    component: () => import('@/views/ai/MatchAnalysis.vue'),
    meta: { title: '人岗匹配分析', requiresAuth: true }
  },
  {
    path: '/ai/optimize',
    name: 'ResumeOptimize',
    component: () => import('@/views/ai/ResumeOptimize.vue'),
    meta: { title: 'AI简历优化', requiresAuth: true }
  },
  // 聊天模块路由
  {
    path: '/chat',
    name: 'ChatList',
    component: () => import('@/views/chat/ChatList.vue'),
    meta: { title: '我的消息', requiresAuth: true }
  },
  {
    path: '/chat/:sessionId',
    name: 'ChatRoom',
    component: () => import('@/views/chat/ChatRoom.vue'),
    meta: { title: '聊天', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - AI招聘系统` : 'AI招聘系统'
  
  // 获取token（直接从localStorage读取，避免store未初始化问题）
  const token = localStorage.getItem('token')
  
  // 判断是否需要登录
  if (to.meta.requiresAuth) {
    if (token) {
      next()
    } else {
      next('/login')
    }
  } else {
    // 如果已登录，访问登录/注册页则跳转到岗位列表
    if ((to.path === '/login' || to.path === '/register') && token) {
      next('/jobs')
    } else {
      next()
    }
  }
})

export default router
