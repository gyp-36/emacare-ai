<template>
  <div class="chat-home">
    <!-- 对话列表侧边栏 -->
    <ConversationSidebar />

    <!-- 主内容区 -->
    <main class="chat-main">
      <!-- 顶部工具栏 -->
      <div class="chat-toolbar">
        <div class="toolbar-title">
          <h2>{{ conversationStore.currentConversation?.title || '情绪输入' }}</h2>
          <span v-if="conversationStore.currentConversation" class="message-count">
            {{ conversationStore.messages.length }} 条消息
          </span>
        </div>

        <div class="toolbar-actions">
          <!-- 分析按钮 -->
          <el-tooltip content="会话分析">
            <el-button text @click="showAnalyzeDialog = true" :disabled="!conversationStore.messages.length">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 12a9 9 0 1 1-6.219-8.56" />
                <polyline points="22 4 12 14.01 9 11.01" />
              </svg>
            </el-button>
          </el-tooltip>

          <!-- 清空对话按钮 -->
          <el-tooltip content="清空对话">
            <el-button text @click="clearConversation" :disabled="!conversationStore.messages.length">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6" />
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
              </svg>
            </el-button>
          </el-tooltip>
        </div>
      </div>

      <!-- 聊天消息区 -->
      <div class="chat-messages-container">
        <ChatMessages />
      </div>

      <!-- 输入区 -->
      <div class="chat-input-container">
        <ChatInput :sending="sending" @send="handleSend" @cancel="handleCancel" />
      </div>
    </main>

    <!-- 手动分析对话框 -->
    <el-dialog
      v-model="showAnalyzeDialog"
      title="会话分析"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="analyze-form">
        <p class="analyze-tip">选择要分析的时间范围</p>
        <el-date-picker
          v-model="dateRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DDTHH:mm:ss"
          :default-time="[new Date(2000, 1, 1, 0, 0, 0), new Date(2000, 1, 1, 23, 59, 59)]"
          style="width: 100%"
        />

        <div v-if="analyzeResult" class="analyze-result">
          <h4>分析结果</h4>
          <div class="result-item">
            <span class="label">情绪摘要：</span>
            <span class="value">{{ analyzeResult.emotionSummary || '暂无' }}</span>
          </div>
          <div class="result-item">
            <span class="label">趋势分析：</span>
            <span class="value">{{ analyzeResult.trendAnalysis || '暂无' }}</span>
          </div>
          <div class="result-item">
            <span class="label">建议：</span>
            <span class="value">{{ analyzeResult.advice || '暂无' }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showAnalyzeDialog = false">关闭</el-button>
        <el-button type="primary" @click="handleManualAnalyze" :loading="analyzing">
          开始分析
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useConversationStore } from '@/stores/conversation'
import ConversationSidebar from '@/components/chat/ConversationSidebar.vue'
import ChatMessages from '@/components/chat/ChatMessages.vue'
import ChatInput from '@/components/chat/ChatInput.vue'

const conversationStore = useConversationStore()
const sending = ref(false)

// 分析对话框
const showAnalyzeDialog = ref(false)
const dateRange = ref([])
const analyzing = ref(false)
const analyzeResult = ref(null)

// 手动分析
const handleManualAnalyze = async () => {
  if (!dateRange.value || dateRange.value.length < 2) {
    ElMessage.warning('请选择时间范围')
    return
  }

  analyzing.value = true
  analyzeResult.value = null

  try {
    const [startTime, endTime] = dateRange.value
    const result = await conversationStore.triggerManualAnalyze(startTime, endTime)

    if (result) {
      analyzeResult.value = result
      ElMessage.success('分析完成')
    } else {
      ElMessage.warning('该时间段暂无数据')
    }
  } catch (error) {
    ElMessage.error('分析失败')
  } finally {
    analyzing.value = false
  }
}

// 发送消息
const handleSend = async (data) => {
  sending.value = true

  try {
    let content = ''
    const attachments = {}

    if (data.type === 'voice') {
      content = data.transcript || '[语音消息]'
      attachments.audio = data.blob
    } else if (data.type === 'expression') {
      content = `[表情识别: ${data.emotionResult?.label || '未知'}]`
      attachments.expression = data.emotionResult
      attachments.expressionImage = data.image
    } else {
      content = data.content || ''
      if (data.images?.length) {
        attachments.images = data.images
      }
      if (data.audio) {
        attachments.audio = data.audio
      }
    }

    await conversationStore.sendMessage(content, attachments)
  } finally {
    sending.value = false
  }
}

// 取消
const handleCancel = (error) => {
  if (error) {
    ElMessage.error(error)
  }
}

// 清空对话
const clearConversation = async () => {
  try {
    await ElMessageBox.confirm('确定要清空当前对话吗？', '清空对话', {
      confirmButtonText: '清空',
      cancelButtonText: '取消',
      type: 'warning'
    })
    conversationStore.messages = []
    ElMessage.success('对话已清空')
  } catch {
    // 用户取消
  }
}
</script>

<style scoped>
.chat-home {
  display: flex;
  flex: 1;
  height: 100%;
  overflow: hidden;
  background-color: var(--color-background);
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  overflow: hidden;
}

.chat-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 24px;
  background-color: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  height: 56px;
  flex-shrink: 0;
}

.toolbar-title {
  flex: 1;
  display: flex;
  align-items: baseline;
  gap: 12px;
  min-width: 0;
}

.toolbar-title h2 {
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.message-count {
  font-size: 12px;
  color: var(--color-text-secondary);
  white-space: nowrap;
}

.toolbar-actions {
  display: flex;
  gap: 8px;
}

.toolbar-actions .el-button {
  color: var(--color-text-secondary);
}

.toolbar-actions .el-button:hover {
  color: var(--color-accent);
}

.chat-messages-container {
  flex: 1;
  overflow: hidden;
  min-height: 0;
}

.chat-input-container {
  flex-shrink: 0;
}

/* 分析对话框样式 */
.analyze-form {
  padding: 8px 0;
}

.analyze-tip {
  margin-bottom: 16px;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.analyze-result {
  margin-top: 20px;
  padding: 16px;
  background-color: var(--color-background);
  border-radius: 8px;
}

.analyze-result h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.result-item {
  margin-bottom: 12px;
  line-height: 1.6;
}

.result-item:last-child {
  margin-bottom: 0;
}

.result-item .label {
  font-weight: 500;
  color: var(--color-text-secondary);
}

.result-item .value {
  color: var(--color-text-primary);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .chat-toolbar {
    padding: 8px 16px;
  }

  .toolbar-title h2 {
    font-size: 16px;
  }
}
</style>
