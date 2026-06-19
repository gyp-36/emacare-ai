import api from './index'

// 情绪分析 API
export const emotionApi = {
  // 情绪文本分析
  analyzeText: (data) => api.post('/emotion/text', data),

  // 融合分析
  fuseAnalyze: (data) => api.post('/emotion/fuse', data),

  // 获取情绪历史
  getHistory: (params) => api.get('/emotion/history', { params }),

  // 获取周报
  getWeeklyReport: () => api.post('/report/weekly'),

  // 获取月报
  getMonthlyReport: () => api.post('/report/monthly')
}
