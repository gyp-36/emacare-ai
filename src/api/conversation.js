import api from './index'

// 对话管理 API
export const conversationApi = {
  // 获取对话列表
  getList: (params) => api.get('/conversation/list', { params }),

  // 创建新对话
  create: (data) => api.post('/conversation/create', data),

  // 获取对话详情
  getById: (id) => api.get(`/conversation/${id}`),

  // 更新对话（标题等）
  update: (id, data) => api.put(`/conversation/${id}`, data),

  // 删除对话
  delete: (id) => api.delete(`/conversation/${id}`),

  // 发送消息
  sendMessage: (id, data) => api.post(`/conversation/${id}/message`, data),

  // 语音情绪分析
  analyzeVoice: (data) => api.post('/emotion/voice', data),

  // 表情图片情绪识别
  analyzeExpression: (data) => api.post('/emotion/expression', data)
}
