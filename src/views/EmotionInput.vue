<template>
  <div class="emotion-input-page">
    <div class="chat-container">
      <!-- 对话气泡 -->
      <div class="chat-messages">
        <div class="message bot-message">
          <div class="message-avatar">🌿</div>
          <div class="message-content">
            <p>嘿，我是小E，很高兴见到你 😊</p>
            <p class="message-hint">今天发生了什么事？或者你想聊聊现在的感受？</p>
          </div>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          :class="['message', msg.type === 'user' ? 'user-message' : 'bot-message']"
        >
          <div class="message-avatar">{{ msg.type === 'user' ? '👤' : '🌿' }}</div>
          <div class="message-content">
            <p>{{ msg.content }}</p>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="emotionStore.loading" class="message bot-message">
          <div class="message-avatar">🌿</div>
          <div class="message-content typing">
            <span class="typing-dot"></span>
            <span class="typing-dot"></span>
            <span class="typing-dot"></span>
          </div>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-area">
        <div class="input-wrapper">
          <textarea
            v-model="inputText"
            placeholder="输入你此刻的心情..."
            rows="3"
            @keydown.enter.ctrl="handleSubmit"
          ></textarea>

          <div class="input-actions">
            <div class="attachment-btns">
              <el-button size="small">📷 添加图片</el-button>
              <el-button size="small">🎤 添加语音</el-button>
            </div>

            <el-button
              type="primary"
              :loading="emotionStore.loading"
              @click="handleSubmit"
            >
              发送 💬
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useEmotionStore } from '@/stores/emotion'
import { ElMessage } from 'element-plus'

const emotionStore = useEmotionStore()
const inputText = ref('')
const messages = ref([])

const handleSubmit = async () => {
  if (!inputText.value.trim()) {
    ElMessage.warning('请输入内容')
    return
  }

  // 添加用户消息
  messages.value.push({
    type: 'user',
    content: inputText.value
  })

  const text = inputText.value
  inputText.value = ''

  try {
    const result = await emotionStore.analyzeText(text)

    // 添加结果消息
    messages.value.push({
      type: 'bot',
      content: `从你的描述中，我感受到了${result.fusedEmotion || '一些'}的情绪...\n\n置信度：${((result.confidence || 0.8) * 100).toFixed(0)}%`
    })
  } catch (error) {
    ElMessage.error('分析失败，请重试')
    messages.value.push({
      type: 'bot',
      content: '抱歉，分析过程中出现了一些问题，请稍后再试。'
    })
  }
}
</script>

<style scoped>
/* CSS Variables - Design Tokens */
.emotion-input-page {
  --color-primary: #6B9B7A;
  --color-accent: #E8A87C;
  --color-background: #FAFAF8;
  --border-radius-card: 16px;
  --spacing-unit: 24px;
  --shadow-card: 0 4px 20px rgba(107, 155, 122, 0.08);
}

.emotion-input-page {
  width: 100%;
  height: 100%;
  background-color: var(--color-background);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: var(--spacing-unit);
}

.chat-container {
  width: 100%;
  max-width: 800px;
  height: 90vh;
  display: flex;
  flex-direction: column;
  background-color: white;
  border-radius: var(--border-radius-card);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

/* 对话气泡区域 */
.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: var(--spacing-unit);
  display: flex;
  flex-direction: column;
  gap: var(--spacing-unit);
}

/* 消息通用样式 */
.message {
  display: flex;
  gap: 12px;
  max-width: 80%;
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

.message-content {
  padding: 12px 16px;
  border-radius: var(--border-radius-card);
  line-height: 1.6;
}

/* 机器人消息 */
.bot-message {
  align-self: flex-start;
}

.bot-message .message-content {
  background-color: white;
  border: 1px solid rgba(107, 155, 122, 0.1);
  box-shadow: var(--shadow-card);
}

.bot-message .message-avatar {
  background-color: var(--color-primary);
}

/* 用户消息 */
.user-message {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.user-message .message-content {
  background-color: var(--color-accent);
  color: white;
}

.user-message .message-avatar {
  background-color: var(--color-accent);
}

.message-hint {
  font-size: 14px;
  opacity: 0.8;
  margin-top: 8px;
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

.typing-dot:nth-child(1) {
  animation-delay: 0s;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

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

/* 输入区域 */
.input-area {
  padding: var(--spacing-unit);
  background-color: white;
  border-top: 1px solid rgba(107, 155, 122, 0.1);
}

.input-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.input-wrapper textarea {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid rgba(107, 155, 122, 0.2);
  border-radius: var(--border-radius-card);
  font-size: 16px;
  resize: none;
  font-family: inherit;
  transition: border-color 0.3s, box-shadow 0.3s;
}

.input-wrapper textarea:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(107, 155, 122, 0.1);
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.attachment-btns {
  display: flex;
  gap: 8px;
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
