import { createRouter, createWebHistory } from 'vue-router'

// JWT 解析函数
function parseJwt(token) {
  try {
    const base64Url = token.split('.')[1]
    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
    const jsonPayload = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(jsonPayload)
  } catch {
    return null
  }
}

// 检查 token 是否过期（提前 5 分钟判定为过期）
function isTokenExpired(token) {
  if (!token) return true
  const payload = parseJwt(token)
  if (!payload || !payload.exp) return true
  const now = Date.now() / 1000
  return payload.exp - 300 < now
}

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

  // 检查 token 是否过期
  if (token && isTokenExpired(token)) {
    localStorage.removeItem('token')
    if (!publicPaths.includes(to.path)) {
      next('/login')
      return
    }
  }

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