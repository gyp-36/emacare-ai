import api from './index'

// 情绪文本分析
export const analyzeText = (data) => api.post('/emotion/text', data)

// 融合分析
export const fuseAnalyze = (data) => api.post('/emotion/fuse', data)

// 获取情绪历史
export const getHistory = (params) => api.get('/emotion/history', { params })

// 获取周报
export const getWeeklyReport = () => api.get('/report/weekly')

// 获取月报
export const getMonthlyReport = () => api.get('/report/monthly')