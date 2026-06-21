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
