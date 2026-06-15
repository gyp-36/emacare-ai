import api from './index'

// 用户登录
export const login = (data) => api.post('/user/login', data)

// 用户注册
export const register = (data) => api.post('/user/register', data)

// 获取用户信息
export const getProfile = () => api.get('/user/profile')

// 更新用户信息
export const updateProfile = (data) => api.put('/user/profile', data)

// 设置紧急联系人
export const setEmergencyContact = (data) => api.put('/user/emergency-contact', data)