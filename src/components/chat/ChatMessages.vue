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
      <!-- 批量操作工具条 -->
      <Transition name="toolbar">
        <div v-if="selectedIds.size > 0" class="batch-toolbar">
          <span class="batch-toolbar__count">已选 {{ selectedIds.size }} 条</span>
          <el-button text @click="handleCancelSelection">取消</el-button>
          <el-button type="danger" plain :loading="batchDeleting" @click="handleBatchDelete">
            批量删除
          </el-button>
        </div>
        <div v-else-if="conversationStore.selectionMode" class="batch-toolbar batch-toolbar--select">
          <span class="batch-toolbar__count">勾选要删除的消息</span>
          <el-button @click="handleCancelSelection">完成</el-button>
        </div>
      </Transition>

      <div
        v-for="(msg, index) in conversationStore.messages"
        :key="msg.id"
        :class="['message', `message-${msg.type}`,
                 { 'message-selected': selectedIds.has(msg.id) }]"
      >
        <!-- 左侧勾选框（选择模式才显示） -->
        <label v-if="conversationStore.selectionMode" class="message-checkbox" @click.stop>
          <input
            type="checkbox"
            :checked="selectedIds.has(msg.id)"
            @change="toggleSelect(msg.id)"
          />
        </label>

        <div class="message-avatar">
          <img v-if="msg.type === 'user' && userStore.avatar" :src="userStore.avatar" class="avatar-img" />
          <span v-else>{{ msg.type === 'user' ? '👤' : '🌿' }}</span>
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

          <!-- 情绪识别结果 -->
          <div v-if="msg.emotionResult" class="emotion-result">
            <span class="emotion-emoji">{{ emotionEmoji(msg.emotionResult.emotionType) }}</span>
            <span class="emotion-label">{{ emotionLabel(msg.emotionResult.emotionType) }}</span>
            <span class="emotion-confidence">{{ ((msg.emotionResult.confidence || 0) * 100).toFixed(0) }}%</span>
          </div>

          <!-- 指标分析占位提示 -->
          <div v-else-if="isMetricsPending && msg.type === 'bot'" class="emotion-pending">
            正在分析情绪指标…
          </div>

          <div class="message-time">{{ formatTime(msg.createdAt) }}</div>

          <!-- 常驻操作条 - 右下角 -->
          <div class="message-actions">
            <button class="action-btn" @click="handleCopy(msg)" title="复制">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
              </svg>
            </button>
            <button
              v-if="msg.type === 'bot'"
              class="action-btn"
              @click="handleRetry(msg)"
              title="重试"
              :disabled="msg.streaming"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 4 23 10 17 10"/>
                <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
              </svg>
            </button>
            <button class="action-btn action-btn--danger" @click="handleDelete(msg)" title="删除">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6"/>
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
              </svg>
            </button>
          </div>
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
import { ref, computed, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useConversationStore } from '@/stores/conversation'
import { useUserStore } from '@/stores/user'

const conversationStore = useConversationStore()
const userStore = useUserStore()
const isMetricsPending = computed(() => conversationStore.isMetricsPending)
const messagesContainer = ref(null)
const imagePreviewVisible = ref(false)
const previewImageUrl = ref('')
const selectedIds = ref(new Set())
const batchDeleting = ref(false)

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

// 情绪编码 -> 中文标签/emoji 兜底映射
const EMOTION_META = {
  happy:    { label: '开心',   emoji: '😊' },
  joy:      { label: '愉悦',   emoji: '😄' },
  sad:      { label: '悲伤',   emoji: '😢' },
  anger:    { label: '愤怒',   emoji: '😠' },
  angry:    { label: '愤怒',   emoji: '😠' },
  anxious:  { label: '焦虑',   emoji: '😰' },
  anxiety:  { label: '焦虑',   emoji: '😰' },
  fear:     { label: '恐惧',   emoji: '😨' },
  calm:     { label: '平静',   emoji: '😌' },
  neutral:  { label: '中性',   emoji: '😐' },
  surprise: { label: '惊讶',   emoji: '😮' },
  disgust:  { label: '厌恶',   emoji: '🤢' }
}
const emotionLabel = (key) => EMOTION_META[key]?.label || key || '未知'
const emotionEmoji = (key) => EMOTION_META[key]?.emoji || '🌿'

// 快捷开始
const handleQuickStart = (text) => {
  conversationStore.sendMessage({ contentType: 1, textContent: text, role: 1 })
}

// 取消选择模式
const handleCancelSelection = () => {
  selectedIds.value = new Set()
  conversationStore.exitSelectionMode()
}

// 切换选中
const toggleSelect = (id) => {
  const next = new Set(selectedIds.value)
  next.has(id) ? next.delete(id) : next.add(id)
  selectedIds.value = next
}

// 复制消息
const handleCopy = async (msg) => {
  try {
    await navigator.clipboard.writeText(msg.content || '')
    ElMessage.success('已复制')
  } catch {
    ElMessage.error('复制失败,请手动选择文本')
  }
}

// 重试 AI 消息
const handleRetry = (msg) => {
  conversationStore.retryMessage(msg.id)
}

// 删除单条消息
const handleDelete = async (msg) => {
  try {
    await ElMessageBox.confirm('确定删除这条消息吗?', '删除消息', {
      confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning'
    })
    await conversationStore.deleteMessage(msg.id)
    ElMessage.success('已删除')
  } catch { /* 用户取消 */ }
}

// 批量删除
const handleBatchDelete = async () => {
  const ids = [...selectedIds.value]
  if (!ids.length) return
  try {
    await ElMessageBox.confirm(
      `确定删除选中的 ${ids.length} 条消息吗?`,
      '批量删除', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' }
    )
    batchDeleting.value = true
    await conversationStore.batchDeleteMessages(ids)
    ElMessage.success(`已删除 ${ids.length} 条`)
    selectedIds.value = new Set()
  } catch { /* 用户取消 */ }
  finally { batchDeleting.value = false }
}

// 监听消息变化，自动滚动
watch(
  () => conversationStore.messages.length,
  () => {
    scrollToBottom()
  }
)

// 监听流式消息内容变化（SSE 持续追加 token 时不增加 length,需要单独监听）
watch(
  () => {
    const msgs = conversationStore.messages
    const last = msgs[msgs.length - 1]
    return last ? `${last.id}::${last.content?.length || 0}::${last.streaming}` : ''
  },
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
  min-height: 0;
  height: 100%;
  overflow-y: scroll;
  padding: 0;
  display: flex;
  flex-direction: column;
  scrollbar-width: thin;
  scrollbar-color: #6B9B7A rgba(107, 155, 122, 0.12);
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
  padding: var(--spacing-unit);
}

.message {
  display: flex;
  gap: 12px;
  max-width: 80%;
}

.message-user {
  align-self: flex-end;
}

.message-bot {
  align-self: flex-start;
}

/* 用户消息: 用 order 控制 avatar 在 content 之后,保持 checkbox 在左 */
.message-user .message-avatar {
  order: 2;
}

.message-user .message-content {
  order: 1;
}

.message-checkbox {
  order: 0;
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
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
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

.emotion-pending {
  font-size: 12px;
  color: #888;
  padding: 4px 8px;
  font-style: italic;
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

/* 批量操作工具条 */
.batch-toolbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  margin-bottom: 8px;
}

.batch-toolbar--select {
  background: rgba(107, 155, 122, 0.06);
  border-bottom: 1px solid rgba(107, 155, 122, 0.15);
}

.batch-toolbar__count {
  flex: 1;
  font-size: 14px;
  color: var(--color-text-primary);
  font-weight: 500;
}

.toolbar-enter-active,
.toolbar-leave-active {
  transition: all 0.2s ease;
}
.toolbar-enter-from,
.toolbar-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

/* 消息勾选框 */
.message-checkbox {
  display: flex;
  align-items: flex-start;
  padding-top: 16px;
  cursor: pointer;
  flex-shrink: 0;
}

.message-checkbox input {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #6B9B7A;
}

.message-selected {
  background: rgba(107, 155, 122, 0.05);
  border-radius: 12px;
  padding: 4px 0;
}

/* 消息操作条 — 右下角 */
.message-actions {
  display: flex;
  gap: 4px;
  margin-top: 8px;
  justify-content: flex-end;
}

.message-bot .message-actions {
  justify-content: flex-start;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  padding: 0;
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: 8px;
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all 0.15s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.06);
}

.action-btn:hover {
  background: rgba(107, 155, 122, 0.12);
  border-color: var(--color-primary);
  color: var(--color-primary);
  box-shadow: 0 2px 6px rgba(107, 155, 122, 0.2);
  transform: translateY(-1px);
}

.action-btn--danger:hover {
  background: rgba(245, 108, 108, 0.12);
  border-color: #f56c6c;
  color: #f56c6c;
  box-shadow: 0 2px 6px rgba(245, 108, 108, 0.2);
}

.action-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 滚动条样式 */
.chat-messages::-webkit-scrollbar {
  width: 10px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(107, 155, 122, 0.12);
  border-radius: 5px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background-color: #6B9B7A;
  border-radius: 5px;
  min-height: 40px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background-color: #5A8A68;
}
</style>
