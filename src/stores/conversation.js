import { defineStore } from 'pinia'
import { conversationApi } from '@/api/conversation'
import { emotionApi } from '@/api/emotion'

export const useConversationStore = defineStore('conversation', {
  state: () => ({
    // 对话列表
    conversationList: [],
    // 当前选中的对话
    currentConversation: null,
    // 当前对话的消息列表
    messages: [],
    // 输入模式: 'text' | 'voice' | 'expression'
    inputMode: 'text',
    // 加载状态
    loading: false,
    // 搜索关键词
    searchQuery: '',
    // 是否显示侧边栏
    sidebarVisible: true
  }),

  getters: {
    // 过滤后的对话列表
    filteredConversations: (state) => {
      if (!state.searchQuery.trim()) {
        return state.conversationList
      }
      const query = state.searchQuery.toLowerCase()
      return state.conversationList.filter(conv =>
        conv.title.toLowerCase().includes(query)
      )
    },

    // 判断是否有选中的对话
    hasActiveConversation: (state) => !!state.currentConversation
  },

  actions: {
    // 获取对话列表
    async fetchConversationList() {
      this.loading = true
      try {
        const res = await conversationApi.getList()
        // 后端返回 { code, msg, data: { current, size, total, records } }
        // axios 拦截器解包后 res = { code, msg, data }
        this.conversationList = res.data?.records || []
      } catch (error) {
        console.error('Failed to fetch conversation list:', error)
        this.conversationList = []
      } finally {
        this.loading = false
      }
    },

    // 创建新对话
    async createConversation(title = '情绪输入') {
      try {
        const res = await conversationApi.create({ title })
        const newConv = res.data
        // 添加到列表开头
        this.conversationList.unshift(newConv)
        // 自动切换到新对话
        await this.selectConversation(newConv.id)
        return newConv
      } catch (error) {
        console.error('Failed to create conversation:', error)
        return null
      }
    },

    // 选择对话
    async selectConversation(id) {
      this.loading = true
      try {
        const res = await conversationApi.getById(id)
        this.currentConversation = res.data
        this.messages = res.data.messages || []
      } catch (error) {
        console.error('Failed to fetch conversation:', error)
        this.currentConversation = null
        this.messages = []
      } finally {
        this.loading = false
      }
    },

    // 更新对话标题
    async updateConversationTitle(id, title) {
      try {
        await conversationApi.update(id, { title })
        const conv = this.conversationList.find(c => c.id === id)
        if (conv) {
          conv.title = title
        }
        if (this.currentConversation?.id === id) {
          this.currentConversation.title = title
        }
      } catch (error) {
        console.error('Failed to update conversation title:', error)
      }
    },

    // 删除对话
    async deleteConversation(id) {
      try {
        await conversationApi.delete(id)
        const index = this.conversationList.findIndex(c => c.id === id)
        if (index !== -1) {
          this.conversationList.splice(index, 1)
        }
        // 如果删除的是当前对话，清空
        if (this.currentConversation?.id === id) {
          this.currentConversation = null
          this.messages = []
        }
      } catch (error) {
        console.error('Failed to delete conversation:', error)
      }
    },

    // 发送消息
    async sendMessage(content, attachments = {}) {
      if (!this.currentConversation) {
        // 如果没有选中对话，自动创建一个
        await this.createConversation()
      }

      const convId = this.currentConversation.id

      // 添加用户消息
      const userMessage = {
        id: Date.now(),
        type: 'user',
        content,
        attachments,
        createdAt: new Date().toISOString()
      }
      this.messages.push(userMessage)

      // 添加占位 AI 消息
      const aiMessage = {
        id: Date.now() + 1,
        type: 'bot',
        content: '',
        createdAt: new Date().toISOString()
      }
      this.messages.push(aiMessage)

      try {
        const res = await conversationApi.sendMessage(convId, {
          content,
          ...attachments
        })
        // 更新 AI 消息内容
        const msgIndex = this.messages.findIndex(m => m.id === aiMessage.id)
        if (msgIndex !== -1) {
          this.messages[msgIndex].content = res.data.content
          this.messages[msgIndex].emotionResult = res.data.emotionResult
        }
        // 更新对话列表中的最后一条消息
        const conv = this.conversationList.find(c => c.id === convId)
        if (conv) {
          conv.lastMessage = content
          conv.updatedAt = new Date().toISOString()
        }
      } catch (error) {
        console.error('Failed to send message:', error)
        // 更新失败消息
        const msgIndex = this.messages.findIndex(m => m.id === aiMessage.id)
        if (msgIndex !== -1) {
          this.messages[msgIndex].content = '抱歉，发送消息失败了，请稍后再试。'
        }
      }
    },

    // 语音情绪分析
    async analyzeVoice(audioFile) {
      this.loading = true
      try {
        const formData = new FormData()
        formData.append('voice', audioFile)
        const res = await conversationApi.analyzeVoice(formData)
        return res.data
      } finally {
        this.loading = false
      }
    },

    // 表情图片识别
    async analyzeExpression(imageFile) {
      this.loading = true
      try {
        const formData = new FormData()
        formData.append('image', imageFile)
        const res = await conversationApi.analyzeExpression(formData)
        return res.data
      } finally {
        this.loading = false
      }
    },

    // 设置输入模式
    setInputMode(mode) {
      this.inputMode = mode
    },

    // 设置搜索关键词
    setSearchQuery(query) {
      this.searchQuery = query
    },

    // 切换侧边栏
    toggleSidebar() {
      this.sidebarVisible = !this.sidebarVisible
    },

    // 手动触发分析
    async triggerManualAnalyze(startTime, endTime) {
      this.loading = true
      try {
        const res = await emotionApi.manualAnalyze({ startTime, endTime })
        return res.data
      } catch (error) {
        console.error('Failed to trigger manual analyze:', error)
        return null
      } finally {
        this.loading = false
      }
    },

    // 获取会话情绪统计
    async fetchSessionStats() {
      if (!this.currentConversation?.id) return null
      try {
        const res = await emotionApi.getSessionStats(this.currentConversation.id)
        return res.data
      } catch (error) {
        console.error('Failed to fetch session stats:', error)
        return null
      }
    },

    // 获取会话汇总
    async fetchSessionSummary() {
      if (!this.currentConversation?.id) return null
      try {
        const res = await emotionApi.getSessionSummary(this.currentConversation.id)
        return res.data
      } catch (error) {
        console.error('Failed to fetch session summary:', error)
        return null
      }
    }
  }
})
