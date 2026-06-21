<template>
  <div class="chat-messages" ref="messagesContainer">
    <!-- 欢迎消息（无对话时显示） -->
    <div v-if="!conversationStore.currentConversation" class="welcome-message">
      <div class="welcome-avatar">🌿</div>
      <h2>嘿，很高兴见到你 😊</h2>
      <p>今天发生了什么事？或者你想聊聊现在的感受？</p>
      <div class="quick-starts">
        <button
          v-for="starter in quickStarts"
          :key="starter"
          class="quick-start-btn"
          @click="handleQuickStart(starter)"
        >
          {{ starter }}
        </button>
      </div>
    </div>

    <!-- 消息列表 -->
    <div v-else class="messages-list">
      <div
        v-for="(msg, index) in conversationStore.messages"
        :key="index"
        :class="['message', `message-${msg.type}`]"
      >
        <div class="message-avatar">
          {{ msg.type === 'user' ? '👤' : '🌿' }}
        </div>
        <div class="message-content">
          <div class="message-text">{{ msg.content }}</div>

          <!-- 图片附件 -->
          <div v-if="msg.attachments?.images?.length" class="message-images">
            <img
              v-for="(img, imgIndex) in msg.attachments.images"
              :key="imgIndex"
              :src="img"
              alt="附件图片"
              class="message-image"
              @click="previewImage(img)"
            />
          </div>

          <!-- 语音附件 -->
          <div v-if="msg.attachments?.audio" class="message-audio">
            <audio :src="msg.attachments.audio" controls />
          </div>

          <!-- 表情识别结果 -->
          <div v-if="msg.emotionResult" class="emotion-result">
            <span class="emotion-emoji">{{ msg.emotionResult.emoji }}</span>
            <span class="emotion-label">{{ msg.emotionResult.label }}</span>
            <span class="emotion-confidence">{{ ((msg.emotionResult.confidence || 0.8) * 100).toFixed(0) }}%</span>
          </div>

          <div class="message-time">{{ formatTime(msg.createdAt) }}</div>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-if="conversationStore.loading" class="message message-bot">
        <div class="message-avatar">🌿</div>
        <div class="message-content typing">
          <span class="typing-dot"></span>
          <span class="typing-dot"></span>
          <span class="typing-dot"></span>
        </div>
      </div>
    </div>

    <!-- 图片预览弹窗 -->
    <el-dialog v-model="imagePreviewVisible" title="图片预览" width="60%">
      <img :src="previewImageUrl" alt="预览图片" class="preview-image" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { useConversationStore } from '@/stores/conversation'

const conversationStore = useConversationStore()
const messagesContainer = ref(null)
const imagePreviewVisible = ref(false)
const previewImageUrl = ref('')

const quickStarts = [
  '今天心情不错',
  '有点低落',
  '工作压力好大',
  '想找人聊聊'
]

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 格式化时间
const formatTime = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date

  // 超过1天显示日期
  if (diff > 24 * 60 * 60 * 1000) {
    return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
  }
  // 超过5分钟显示时间
  if (diff > 5 * 60 * 1000) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  return '刚刚'
}

// 预览图片
const previewImage = (url) => {
  previewImageUrl.value = url
  imagePreviewVisible.value = true
}

// 快捷开始
const handleQuickStart = (text) => {
  conversationStore.sendMessage(text)
}

// 监听消息变化，自动滚动
watch(
  () => conversationStore.messages.length,
  () => {
    scrollToBottom()
  }
)

// 监听加载状态变化
watch(
  () => conversationStore.loading,
  (loading) => {
    if (!loading) {
      scrollToBottom()
    }
  }
)
</script>

<style scoped>
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: var(--spacing-unit);
  display: flex;
  flex-direction: column;
}

.welcome-message {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  text-align: center;
  padding: 40px;
}

.welcome-avatar {
  font-size: 64px;
  margin-bottom: 24px;
}

.welcome-message h2 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 12px;
}

.welcome-message p {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin-bottom: 32px;
}

.quick-starts {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
  max-width: 500px;
}

.quick-start-btn {
  padding: 12px 20px;
  background-color: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  font-size: 14px;
  color: var(--color-text-primary);
  cursor: pointer;
  transition: all 0.15s ease;
}

.quick-start-btn:hover {
  background-color: rgba(107, 155, 122, 0.1);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-unit);
}

.message {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.message-user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-bot {
  align-self: flex-start;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: var(--color-background);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message-user .message-avatar {
  background-color: var(--color-accent);
}

.message-bot .message-avatar {
  background-color: var(--color-primary);
}

.message-content {
  padding: 12px 16px;
  border-radius: var(--radius-card);
  line-height: 1.6;
}

.message-bot .message-content {
  background-color: var(--color-surface);
  border: 1px solid rgba(107, 155, 122, 0.1);
  box-shadow: var(--shadow-card);
}

.message-user .message-content {
  background-color: var(--color-accent);
  color: white;
}

.message-text {
  white-space: pre-wrap;
  word-break: break-word;
}

.message-images {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.message-image {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  object-fit: cover;
  cursor: pointer;
  transition: transform 0.15s ease;
}

.message-image:hover {
  transform: scale(1.02);
}

.message-audio {
  margin-top: 8px;
}

.message-audio audio {
  height: 36px;
  border-radius: 18px;
}

.emotion-result {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  padding: 8px 12px;
  background-color: rgba(107, 155, 122, 0.08);
  border-radius: 8px;
  font-size: 14px;
}

.emotion-emoji {
  font-size: 18px;
}

.emotion-label {
  color: var(--color-text-primary);
  font-weight: 500;
}

.emotion-confidence {
  color: var(--color-text-secondary);
  margin-left: auto;
}

.message-time {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.7);
  margin-top: 4px;
  text-align: right;
}

.message-bot .message-time {
  color: var(--color-text-secondary);
  opacity: 0.7;
}

/* 打字机效果 */
.typing {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 16px 20px;
}

.typing-dot {
  width: 8px;
  height: 8px;
  background-color: var(--color-primary);
  border-radius: 50%;
  animation: typing-bounce 1.4s infinite ease-in-out;
}

.typing-dot:nth-child(1) { animation-delay: 0s; }
.typing-dot:nth-child(2) { animation-delay: 0.2s; }
.typing-dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing-bounce {
  0%, 80%, 100% {
    transform: scale(1);
    opacity: 0.5;
  }
  40% {
    transform: scale(1.2);
    opacity: 1;
  }
}

.preview-image {
  width: 100%;
  max-height: 80vh;
  object-fit: contain;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: transparent;
}

.chat-messages::-webkit-scrollbar-thumb {
  background-color: rgba(107, 155, 122, 0.3);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background-color: rgba(107, 155, 122, 0.5);
}
</style>
