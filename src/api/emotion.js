import api from './index'

// 情绪分析 API
export const emotionApi = {
  // 情绪文本分析
  analyzeText: (data) => api.post('/emotion/text', data),

  // 融合分析
  fuseAnalyze: (data) => api.post('/emotion/fuse', data),

  // 获取情绪历史
  getHistory: (params) => api.get('/emotion/history', { params }),

  // 智能混合分析
  analyze: (data) => api.post('/emotion/analyze', data),

  // 手动触发分析
  manualAnalyze: (data) => api.post('/emotion/manual-analyze', data),

  // 获取会话情绪统计
  getSessionStats: (conversationId) => api.get(`/emotion/session/${conversationId}/stats`),

  // 获取会话汇总
  getSessionSummary: (conversationId) => api.get(`/emotion/session/${conversationId}/summary`),

  // 获取报告列表
  getReportList: (params) => api.get('/report/list', { params }),

  // 获取单条报告详情
  getReportDetail: (id) => api.get(`/report/${id}`),

  // 获取周报
  getWeeklyReport: () => api.post('/report/weekly'),

  // 获取月报
  getMonthlyReport: () => api.post('/report/monthly')
}
