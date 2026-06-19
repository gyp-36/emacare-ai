import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  // 公开路由（无布局）
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue')
  },

  // 受保护路由（嵌套在 MainLayout 内）
  {
    path: '/',
    component: () => import('@/components/MainLayout.vue'),
    children: [
      {
        path: '',
        name: 'EmotionInput',
        component: () => import('@/views/EmotionInput.vue')
      },
      {
        path: 'result',
        name: 'Result',
        component: () => import('@/views/Result.vue')
      },
      {
        path: 'history',
        name: 'History',
        component: () => import('@/views/History.vue')
      },
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/Settings.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const publicPaths = ['/login', '/register']

  if (!token && !publicPaths.includes(to.path)) {
    // 未登录且访问非公开页面，重定向到登录页
    next('/login')
  } else if (token && publicPaths.includes(to.path)) {
    // 已登录用户访问公开页面，跳转到首页
    next('/')
  } else {
    next()
  }
})

export default router