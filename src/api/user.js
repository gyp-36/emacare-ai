import api from './index'

// 用户 API
export const userApi = {
  // 用户登录
  login: (data) => api.post('/user/login', data),

  // 用户注册
  register: (data) => api.post('/user/register', data),

  // 获取用户信息
  getProfile: () => api.get('/user/profile'),

  // 更新用户信息
  updateProfile: (data) => api.put('/user/profile', data),

  // 设置紧急联系人
  setEmergencyContact: (data) => api.put('/user/emergency-contact', data)
}
