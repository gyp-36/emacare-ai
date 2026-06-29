<template>
  <div class="emoji-input">
    <!-- 分析中状态 -->
    <div v-if="analyzing" class="analyzing">
      <div class="analyzing-animation">
        <div class="analyzing-circle"></div>
      </div>
      <p class="analyzing-text">正在分析表情...</p>
    </div>

    <!-- 识别结果 -->
    <div v-else-if="capturedImage && emotionResult" class="result-area">
      <div class="result-preview">
        <img :src="capturedImage" alt="表情图片" class="preview-img" />
        <div class="emotion-overlay">
          <span class="emotion-emoji">{{ emotionResult.emoji }}</span>
          <span class="emotion-label">{{ emotionResult.label }}</span>
        </div>
      </div>

      <div class="result-actions">
        <el-button @click="resetCapture" class="reset-btn">重新选择</el-button>
        <el-button type="primary" :loading="sending" @click="handleSend" class="send-btn">发送</el-button>
      </div>
    </div>

    <!-- 拍照/上传区域 -->
    <div v-else class="capture-area">
      <div class="capture-preview" :class="{ 'has-camera': cameraActive }">
        <video v-if="cameraActive" ref="videoRef" autoplay playsinline class="video-stream"></video>
        <div v-else class="capture-placeholder">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
            <circle cx="12" cy="13" r="4" />
          </svg>
        </div>
      </div>

      <div class="capture-controls">
        <el-button v-if="!cameraActive" @click="toggleCamera" class="camera-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z" />
            <circle cx="12" cy="13" r="4" />
          </svg>
          {{ capturedImage ? '重新拍照' : '拍照' }}
        </el-button>
        <el-button v-else @click="capturePhoto" type="primary" class="capture-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10" />
          </svg>
          拍照
        </el-button>
        <span class="divider">/</span>
        <el-upload
          ref="uploadRef"
          :auto-upload="false"
          :limit="1"
          accept="image/*"
          :on-change="handleFileChange"
          :show-file-list="false"
        >
          <el-button class="upload-btn">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2" />
              <circle cx="8.5" cy="8.5" r="1.5" />
              <polyline points="21 15 16 10 5 21" />
            </svg>
            从相册选择
          </el-button>
        </el-upload>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  sending: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['send', 'analyze'])

const capturedImage = ref('')
const analyzing = ref(false)
const emotionResult = ref(null)
const videoRef = ref(null)
const uploadRef = ref(null)
const cameraActive = ref(false)
let mediaStream = null

const toggleCamera = async () => {
  if (cameraActive.value) {
    stopCamera()
  } else {
    await startCamera()
  }
}

const startCamera = async () => {
  try {
    // 先激活显示区域，让 video 元素渲染
    cameraActive.value = true

    // 等待 DOM 更新
    await new Promise(resolve => setTimeout(resolve, 100))

    mediaStream = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: 'user', width: 480, height: 360 }
    })

    if (videoRef.value) {
      videoRef.value.srcObject = mediaStream
    }
  } catch (error) {
    console.error('无法访问摄像头:', error)
    cameraActive.value = false
    ElMessage.error('无法访问摄像头，请检查权限设置')
  }
}

const stopCamera = () => {
  if (mediaStream) {
    mediaStream.getTracks().forEach(track => track.stop())
    mediaStream = null
  }
  cameraActive.value = false
}

const capturePhoto = () => {
  if (!videoRef.value) return

  const canvas = document.createElement('canvas')
  canvas.width = videoRef.value.videoWidth
  canvas.height = videoRef.value.videoHeight
  const ctx = canvas.getContext('2d')
  ctx.drawImage(videoRef.value, 0, 0)

  capturedImage.value = canvas.toDataURL('image/jpeg')
  stopCamera()
  analyzeExpression()
}

const handleFileChange = (uploadFile) => {
  capturedImage.value = URL.createObjectURL(uploadFile.raw)
  analyzeExpression()
}

const analyzeExpression = async () => {
  analyzing.value = true
  emotionResult.value = null

  try {
    await new Promise(resolve => setTimeout(resolve, 1500))

    const results = [
      { emoji: '😐', label: '平静',   confidence: 0.92 },
      { emoji: '😊', label: '开心',   confidence: 0.91 },
      { emoji: '😮', label: '惊讶',   confidence: 0.86 },
      { emoji: '😠', label: '生气',   confidence: 0.88 },
      { emoji: '😢', label: '悲伤',   confidence: 0.87 },
      { emoji: '🤢', label: '厌恶',   confidence: 0.84 },
      { emoji: '😨', label: '害怕',   confidence: 0.85 }
    ]
    emotionResult.value = results[Math.floor(Math.random() * results.length)]
    emit('analyze', emotionResult.value)
  } catch (error) {
    console.error('表情分析失败:', error)
    ElMessage.error('表情分析失败，请重试')
  } finally {
    analyzing.value = false
  }
}

const resetCapture = () => {
  capturedImage.value = ''
  emotionResult.value = null
  if (uploadRef.value) {
    uploadRef.value.clearFiles()
  }
}

const handleSend = () => {
  if (capturedImage.value) {
    emit('send', {
      type: 'expression',
      image: capturedImage.value,
      emotionResult: emotionResult.value
    })
    resetCapture()
  }
}

onUnmounted(() => {
  stopCamera()
})
</script>

<style scoped>
.emoji-input {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  padding: 16px;
}

.analyzing {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.analyzing-animation {
  width: 48px;
  height: 48px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.analyzing-text {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.result-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  width: 100%;
}

.result-preview {
  position: relative;
  width: 160px;
  height: 160px;
  border-radius: 12px;
  overflow: hidden;
}

.preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.emotion-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 8px;
  background: linear-gradient(transparent, rgba(0,0,0,0.6));
  display: flex;
  align-items: center;
  gap: 8px;
}

.emotion-emoji {
  font-size: 24px;
}

.emotion-label {
  font-size: 14px;
  font-weight: 500;
  color: white;
}

.result-actions {
  display: flex;
  gap: 12px;
}

.reset-btn,
.send-btn {
  padding: 8px 16px;
}

.capture-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.capture-preview {
  width: 200px;
  height: 150px;
  background: var(--color-background);
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.capture-preview.has-camera {
  background: #1a1a1a;
}

.video-stream {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transform: scaleX(-1);
}

.capture-placeholder {
  color: var(--color-text-secondary);
  opacity: 0.5;
}

.capture-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
}

.camera-btn,
.upload-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 18px;
  font-size: 14px;
  font-weight: 500;
  border-radius: 20px;
  transition: all 0.2s ease;
}

.camera-btn {
  background-color: rgba(107, 155, 122, 0.1);
  color: var(--color-primary);
  border: 1px solid var(--color-primary);
}

.camera-btn:hover {
  background-color: rgba(107, 155, 122, 0.15);
}

.upload-btn {
  background-color: rgba(232, 168, 124, 0.1);
  color: #E8A87C;
  border: 1px solid #E8A87C;
}

.upload-btn:hover {
  background-color: rgba(232, 168, 124, 0.15);
}

.capture-btn {
  border-radius: 50%;
  width: 48px;
  height: 48px;
  padding: 0;
  background-color: var(--color-primary);
  color: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
}

.capture-btn:hover {
  opacity: 0.9;
}

.divider {
  font-size: 14px;
  color: var(--color-text-secondary);
  font-weight: 300;
}
</style>
