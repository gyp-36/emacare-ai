import { defineStore } from 'pinia'
import { conversationApi, sendMessageStream } from '@/api/conversation'
import { emotionApi } from '@/api/emotion'

// 后端消息字段 → 前端渲染字段
function normalizeMessage(msg) {
  if (!msg) return msg
  return {
    ...msg,
    type: msg.role === 2 ? 'bot' : 'user',
    content: msg.textContent || msg.content || '',
    createdAt: msg.createTime || msg.createdAt
  }
}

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
    sidebarVisible: true,
    // 指标分析等待状态
    metricsPending: false,
    // 是否进入选择模式（显示勾选框）
    selectionMode: false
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
    hasActiveConversation: (state) => !!state.currentConversation,

    // 指标分析是否等待中
    isMetricsPending: (state) => state.metricsPending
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
    async createConversation(title = '') {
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
        // 先获取对话详情
        const convRes = await conversationApi.getById(id)
        this.currentConversation = convRes.data
        // 再获取消息列表（分页,默认 page=1 size=50）
        const msgRes = await conversationApi.getMessageList(id)
        // 后端字段转前端格式: textContent→content, role→type, createTime→createdAt
        this.messages = (msgRes.data?.records || []).map(normalizeMessage)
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

    // 流式发送消息（统一三模态：文本/语音/表情）
    // payload: { contentType, textContent, voiceData, faceData, emotionType, emotionConfidence, riskLevel, role, attachments }
    async sendMessage(payload = {}) {
      if (!this.currentConversation) {
        await this.createConversation()
      }
      if (!this.currentConversation) {
        return
      }

      const convId = this.currentConversation.id
      const {
        contentType = 1,
        textContent = '',
        role = 1,
        attachments = {},
        emotionType = null,
        emotionConfidence = null,
        riskLevel = null,
        voiceData = null,
        faceAttachmentId = null,
        faceData = null
      } = payload

      // 用户消息
      const userMessage = {
        id: Date.now(),
        type: 'user',
        content: textContent || (contentType === 2 ? '[语音消息]' : contentType === 3 ? '[表情消息]' : ''),
        contentType,
        attachments,
        createdAt: new Date().toISOString()
      }
      this.messages.push(userMessage)

      // 占位 AI 消息
      const aiMessage = {
        id: Date.now() + 1,
        type: 'bot',
        content: '',
        contentType,
        emotionResult: null,
        riskLevel: null,
        streaming: true,
        createdAt: new Date().toISOString()
      }
      this.messages.push(aiMessage)

      const msgIndex = this.messages.findIndex(m => m.id === aiMessage.id)
      const updateAi = (patch) => {
        if (msgIndex === -1) return
        this.messages[msgIndex] = { ...this.messages[msgIndex], ...patch }
      }

      const finalText = (() => {
        switch (contentType) {
          case 2: return '[语音消息]'
          case 3: return '[表情消息]'
          default: return textContent
        }
      })()

      sendMessageStream(convId, {
        role,
        contentType,
        textContent,
        voiceData,
        faceAttachmentId,
        faceData,
        emotionType,
        emotionConfidence,
        riskLevel
      }, {
        onStart: (data) => {
          if (data?.messageId) {
            updateAi({ serverMessageId: data.messageId })
          }
        },
        onInterimDone: ({ messageId, fullText, hasEmotion }) => {
          updateAi({ content: fullText ?? '', streaming: false })
          this.metricsPending = !hasEmotion
        },
        onChunk: (data) => {
          if (msgIndex === -1) return
          const token = data?.token || ''
          if (!token) return
          this.messages[msgIndex].content += token
        },
        onEmotion: (data) => {
          updateAi({
            emotionResult: {
              emotionType: data?.emotionType,
              confidence: data?.confidence,
              analysisSource: data?.analysisSource
            }
          })
          this.metricsPending = false
        },
        onRisk: (data) => {
          updateAi({ riskLevel: data?.riskLevel })
        },
        onDone: (data) => {
          updateAi({
            streaming: false,
            content: data?.fullText || this.messages[msgIndex].content || finalText
          })
          // 更新对话列表最后一条
          const conv = this.conversationList.find(c => c.id === convId)
          if (conv) {
            conv.lastMessage = finalText
            conv.updatedAt = new Date().toISOString()
          }
          // 无标题时从后端同步 AI 生成的标题
          if (!this.currentConversation.title || this.currentConversation.title === '') {
            conversationApi.generateTitle(convId).then(res => {
              if (res.data) {
                this.currentConversation.title = res.data
                if (conv) conv.title = res.data
              }
            }).catch(() => {})
          }
        },
        onError: (data) => {
          updateAi({
            streaming: false,
            content: data?.message ? `抱歉，${data.message}` : '抱歉，发送消息失败了，请稍后再试。'
          })
        }
      })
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

    // 进入选择模式
    enterSelectionMode() {
      this.selectionMode = true
    },

    // 退出选择模式
    exitSelectionMode() {
      this.selectionMode = false
      // 清除已有勾选
    },

    // 清空当前会话（选择删除模式）
    clearConversation() {
      this.enterSelectionMode()
    },

    // 删除单条消息(乐观更新 + 失败回滚)
    async deleteMessage(msgId) {
      const idx = this.messages.findIndex(m => m.id === msgId)
      if (idx === -1) return false
      // 保存被删消息用于回滚
      const removed = this.messages.splice(idx, 1)[0]
      try {
        await conversationApi.deleteMessage(this.currentConversation.id, msgId)
        return true
      } catch (err) {
        // 回滚：插回原位
        this.messages.splice(idx, 0, removed)
        throw err
      }
    },

    // 批量删除消息(乐观更新 + 失败回滚)
    async batchDeleteMessages(msgIds) {
      const ids = new Set(msgIds)
      const removed = this.messages.filter(m => ids.has(m.id))
      this.messages = this.messages.filter(m => !ids.has(m.id))
      try {
        await conversationApi.batchDeleteMessages(this.currentConversation.id, [...ids])
        return removed.length
      } catch (err) {
        // 失败回滚：按 createdAt 顺序插回
        const restored = [...this.messages]
        for (const m of removed) {
          const insertAt = restored.findIndex(x => new Date(x.createdAt) > new Date(m.createdAt))
          restored.splice(insertAt === -1 ? restored.length : insertAt, 0, m)
        }
        this.messages = restored
        throw err
      }
    },

    // 重试 AI 消息(覆盖原消息,重新流式)
    async retryMessage(botMsgId) {
      // 找 bot 消息
      const idx = this.messages.findIndex(m => m.id === botMsgId && m.type === 'bot')
      if (idx === -1) return

      // 找前一条 user 消息
      let userIdx = -1
      for (let i = idx - 1; i >= 0; i--) {
        if (this.messages[i].type === 'user') { userIdx = i; break }
      }
      if (userIdx === -1) return
      const userMsg = this.messages[userIdx]

      // 清空原 AI 消息并标记 streaming
      this.messages[idx] = {
        ...this.messages[idx],
        content: '',
        emotionResult: null,
        riskLevel: null,
        streaming: true
      }

      // 仅支持文本消息重试
      if (userMsg.contentType !== 1) {
        this.messages[idx] = {
          ...this.messages[idx],
          streaming: false,
          content: '该类型消息暂不支持重试(仅文本消息可重试)'
        }
        return
      }

      sendMessageStream(this.currentConversation.id, {
        role: 1,
        contentType: 1,
        textContent: userMsg.content || ''
      }, {
        onStart: (data) => {
          if (data?.messageId) this.messages[idx].serverMessageId = data.messageId
        },
        onChunk: (data) => {
          if (data?.token) this.messages[idx].content += data.token
        },
        onEmotion: (data) => {
          this.messages[idx].emotionResult = {
            emotionType: data?.emotionType,
            confidence: data?.confidence,
            analysisSource: data?.analysisSource
          }
        },
        onRisk: (data) => {
          this.messages[idx].riskLevel = data?.riskLevel
        },
        onDone: () => {
          this.messages[idx].streaming = false
        },
        onError: (data) => {
          this.messages[idx].streaming = false
          this.messages[idx].content = data?.message ? `抱歉,${data.message}` : '抱歉,重试失败'
        }
      })
    },

    // 手动触发分析
    async triggerManualAnalyze(startTime, endTime, conversationId) {
      this.loading = true
      try {
        const res = await emotionApi.manualAnalyze({ startTime, endTime, conversationId })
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
