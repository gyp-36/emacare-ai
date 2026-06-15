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
              <!-- 图片预览 -->
              <div v-if="imageList.length" class="image-preview">
                <div v-for="(img, index) in imageList" :key="index" class="image-item">
                  <img :src="img.url" :alt="img.name" />
                  <el-button link class="remove-btn" @click="removeImage(index)">×</el-button>
                </div>
              </div>

              <!-- 语音预览 -->
              <div v-if="audioUrl" class="audio-preview">
                <div class="audio-player">
                  <span class="audio-icon">🎤</span>
                  <audio :src="audioUrl" controls />
                  <el-button link @click="handleAudioRemove">×</el-button>
                </div>
              </div>

              <!-- 图片上传按钮 -->
              <el-upload
                ref="imageUploadRef"
                :auto-upload="false"
                :limit="3"
                accept="image/*"
                multiple
                :on-change="handleImageChange"
                :on-remove="handleImageRemove"
                :show-file-list="false"
              >
                <el-button size="small">📷 添加图片{{ imageList.length > 0 ? ` (${imageList.length}/3)` : '' }}</el-button>
              </el-upload>

              <!-- 语音上传按钮 -->
              <el-upload
                ref="audioUploadRef"
                :auto-upload="false"
                :limit="1"
                accept="audio/*"
                :on-change="handleAudioChange"
                :on-remove="handleAudioRemove"
                :show-file-list="false"
              >
                <el-button size="small">🎤 添加语音{{ audioUrl ? ' ✓' : '' }}</el-button>
              </el-upload>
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
const imageList = ref([])
const imageUploadRef = ref()
const audioFile = ref(null)
const audioUrl = ref('')
const audioUploadRef = ref()

// 图片上传相关方法
const handleImageChange = (uploadFile, uploadFiles) => {
  imageList.value = uploadFiles.map(f => ({
    url: URL.createObjectURL(f.raw),
    name: f.name,
    file: f.raw
  }))
}

const handleImageRemove = (file, fileList) => {
  imageList.value = fileList.map(f => ({
    url: URL.createObjectURL(f.raw),
    name: f.name,
    file: f.raw
  }))
}

const removeImage = (index) => {
  imageList.value.splice(index, 1)
  // 同步更新 el-upload 的文件列表
  if (imageUploadRef.value) {
    const uploadFiles = imageUploadRef.value.uploadFiles || []
    uploadFiles.splice(index, 1)
    imageUploadRef.value.uploadFiles = uploadFiles
  }
}

const removeAllImages = () => {
  imageList.value = []
  if (imageUploadRef.value) {
    imageUploadRef.value.clearFiles()
  }
}

// 语音上传相关方法
const handleAudioChange = (uploadFile) => {
  audioFile.value = uploadFile.raw
  audioUrl.value = URL.createObjectURL(uploadFile.raw)
}

const handleAudioRemove = () => {
  audioFile.value = null
  audioUrl.value = ''
  if (audioUploadRef.value) {
    audioUploadRef.value.clearFiles()
  }
}

const handleSubmit = async () => {
  if (!inputText.value.trim() && imageList.value.length === 0 && !audioFile.value) {
    ElMessage.warning('请输入内容或添加图片/语音')
    return
  }

  // 添加用户消息（包含图片信息）
  const userMessage = {
    type: 'user',
    content: inputText.value,
    images: imageList.value.map(img => img.url),
    hasAudio: !!audioFile.value
  }
  messages.value.push(userMessage)

  const text = inputText.value
  inputText.value = ''

  try {
    // 准备 FormData
    const formData = new FormData()
    if (text.trim()) {
      formData.append('textContent', text)
    }
    // 添加图片
    imageList.value.forEach(img => {
      formData.append('images', img.file)
    })
    // 添加语音
    if (audioFile.value) {
      formData.append('voice', audioFile.value)
    }

    // 调用融合分析 API
    const result = await emotionStore.fuseAnalyze(formData)

    // 添加结果消息
    messages.value.push({
      type: 'bot',
      content: `从你的描述中，我感受到了${result.fusedEmotion || '一些'}的情绪...\n\n置信度：${((result.confidence || 0.8) * 100).toFixed(0)}%`
    })

    // 清空图片和语音
    removeAllImages()
    handleAudioRemove()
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
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
}

/* 图片预览样式 */
.image-preview {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-right: 8px;
}

/* 语音预览样式 */
.audio-preview {
  margin-right: 8px;
}

.audio-player {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: rgba(107, 155, 122, 0.1);
  border-radius: 8px;
}

.audio-icon {
  font-size: 20px;
}

.audio-player audio {
  height: 32px;
}

.image-item {
  position: relative;
  width: 60px;
  height: 60px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid rgba(107, 155, 122, 0.2);
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-item .remove-btn {
  position: absolute;
  top: 2px;
  right: 2px;
  padding: 2px 4px;
  min-height: auto;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  border: none;
  border-radius: 50%;
  font-size: 14px;
  line-height: 1;
  opacity: 0;
  transition: opacity 0.2s;
}

.image-item:hover .remove-btn {
  opacity: 1;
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
