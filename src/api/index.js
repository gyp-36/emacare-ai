import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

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
  return payload.exp - 300 < now // 提前 5 分钟
}

// 清除 token 并重定向
function clearTokenAndRedirect() {
  localStorage.removeItem('token')
  window.location.href = '/login'
}

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    // register 和 login 不需要 token
    if (config.url.includes('/user/register') || config.url.includes('/user/login')) {
      return config
    }

    const token = localStorage.getItem('token')

    // 检查 token 是否过期
    if (isTokenExpired(token)) {
      clearTokenAndRedirect()
      return Promise.reject(new Error('Token expired'))
    }

    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      clearTokenAndRedirect()
    }
    return Promise.reject(error)
  }
)

export default api