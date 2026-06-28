import axios from 'axios'

const api = axios.create({
  baseURL: '/',
  timeout: 30000
})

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
    if (token) {
      // Sa-Token 默认从 header 中读取 token，key 为 "satoken"
      config.headers['satoken'] = token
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
