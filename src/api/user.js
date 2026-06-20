import api from './index'

// 用户 API
export const userApi = {
  // 用户登录
  login: (data) => api.post('/user/login', data),

  // 用户注册
  register: (data) => api.post('/user/register', data),

  // 获取用户信息（包含紧急联系人）
  getProfile: () => api.get('/user/info'),

  // 更新用户信息（包含紧急联系人）
  updateProfile: (data) => api.put('/user/profile', data)
}
