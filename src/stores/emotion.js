import { defineStore } from 'pinia'
import { emotionApi } from '@/api/emotion'

export const useEmotionStore = defineStore('emotion', {
  state: () => ({
    currentResult: null,
    historyList: [],
    weeklyReport: null,
    monthlyReport: null,
    loading: false
  }),

  actions: {
    async analyzeText(textContent) {
      this.loading = true
      try {
        const res = await emotionApi.analyzeText({ textContent })
        this.currentResult = res.data
        return res.data
      } finally {
        this.loading = false
      }
    },

    async fuseAnalyze(data) {
      this.loading = true
      try {
        const res = await emotionApi.fuseAnalyze(data)
        this.currentResult = res.data
        return res.data
      } finally {
        this.loading = false
      }
    },

    async fetchHistory(params = {}) {
      try {
        const res = await emotionApi.getHistory(params)
        this.historyList = res.data.records || []
        return res.data
      } catch (error) {
        console.error('Failed to fetch history:', error)
        return { records: [] }
      }
    },

    async fetchWeeklyReport() {
      try {
        const res = await emotionApi.getWeeklyReport()
        this.weeklyReport = res.data
        return res.data
      } catch (error) {
        console.error('Failed to fetch weekly report:', error)
        return null
      }
    }
  }
})