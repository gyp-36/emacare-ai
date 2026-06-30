<template>
  <div class="voice-input">
    <!-- 录音状态 -->
    <div v-if="isRecording" class="recording-area">
      <div class="waveform-container">
        <div class="waveform">
          <div
            v-for="i in 16"
            :key="i"
            class="wave-bar"
            :style="{ height: waveHeights[i - 1] + '%' }"
          ></div>
        </div>
      </div>

      <div class="recording-time">
        {{ formatTime(recordingTime) }}
      </div>

      <div v-if="transcriptText" class="transcript-preview">
        <span class="transcript-text">{{ transcriptText }}</span>
      </div>

      <div class="recording-actions">
        <el-button @click="cancelRecording" class="cancel-btn">
          取消
        </el-button>
        <el-button type="primary" @click="stopRecording" class="send-btn">
          发送
        </el-button>
      </div>
    </div>

    <!-- 音频预览 -->
    <div v-else-if="audioBlob" class="preview-area">
      <div class="preview-left">
        <el-button
          circle
          class="play-btn"
          @click="togglePlay"
        >
          <svg v-if="!isPlaying" width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <polygon points="5 3 19 12 5 21 5 3" />
          </svg>
          <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <rect x="6" y="4" width="4" height="16" />
            <rect x="14" y="4" width="4" height="16" />
          </svg>
        </el-button>
        <audio ref="audioRef" :src="audioUrl" @ended="isPlaying = false" />
        <div class="preview-text">
          <span class="preview-title">{{ audioLabel }} {{ formatTime(audioDuration) }}</span>
        </div>
      </div>
      <div class="preview-controls">
        <el-button @click="discardRecording" class="action-btn">删除</el-button>
        <el-button type="primary" @click="handleSend" :loading="sending" class="action-btn">发送</el-button>
      </div>
    </div>

    <!-- 初始状态 -->
    <div v-else class="idle-area">
      <el-button @click="triggerUpload" class="upload-btn">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
          <polyline points="17 8 12 3 7 8" />
          <line x1="12" y1="3" x2="12" y2="15" />
        </svg>
        上传音频
      </el-button>
      <el-button type="primary" class="start-record-btn" @click="startRecording">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z" />
          <path d="M19 10v2a7 7 0 0 1-14 0v-2" />
          <line x1="12" y1="19" x2="12" y2="23" />
          <line x1="8" y1="23" x2="16" y2="23" />
        </svg>
        开始录音
      </el-button>
      <input ref="fileInputRef" type="file" accept="audio/*" style="display:none" @change="handleFileChange">
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'

const props = defineProps({
  sending: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['send', 'cancel'])

const isRecording = ref(false)
const recordingTime = ref(0)
const audioBlob = ref(null)
const audioUrl = ref('')
const audioDuration = ref(0)
const audioRef = ref(null)
const isPlaying = ref(false)
const waveHeights = ref(Array(16).fill(20))
const transcriptText = ref('')
const audioLabel = ref('录音')  // '录音' | '上传音频'
const fileInputRef = ref(null)
let mediaRecorder = null
let recordingInterval = null
let audioChunks = []

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

const generateWave = () => {
  waveHeights.value = Array(16).fill(0).map(() => Math.random() * 60 + 20)
}

const togglePlay = () => {
  if (!audioRef.value) return

  if (isPlaying.value) {
    audioRef.value.pause()
    audioRef.value.currentTime = 0
    isPlaying.value = false
  } else {
    audioRef.value.play()
    isPlaying.value = true
  }
}

const startRecording = async () => {
  try {
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    mediaRecorder = new MediaRecorder(stream)
    audioChunks = []

    mediaRecorder.ondataavailable = (e) => {
      audioChunks.push(e.data)
    }

    mediaRecorder.onstop = () => {
      audioBlob.value = new Blob(audioChunks, { type: 'audio/webm' })
      audioUrl.value = URL.createObjectURL(audioBlob.value)
      audioLabel.value = '录音'
      const audio = new Audio(audioUrl.value)
      audio.onloadedmetadata = () => {
        audioDuration.value = Math.floor(audio.duration) || 0
      }
      stream.getTracks().forEach(track => track.stop())
    }

    mediaRecorder.start()
    isRecording.value = true
    recordingTime.value = 0
    transcriptText.value = ''

    recordingInterval = setInterval(() => {
      recordingTime.value++
      generateWave()
    }, 1000)
  } catch (error) {
    console.error('无法访问麦克风:', error)
    emit('cancel', '无法访问麦克风，请检查权限设置')
  }
}

const stopRecording = () => {
  if (mediaRecorder && mediaRecorder.state !== 'inactive') {
    mediaRecorder.stop()
    isRecording.value = false
    clearInterval(recordingInterval)
    waveHeights.value = Array(16).fill(20)
  }
}

const cancelRecording = () => {
  if (mediaRecorder && mediaRecorder.state !== 'inactive') {
    mediaRecorder.stop()
  }
  isRecording.value = false
  clearInterval(recordingInterval)
  recordingTime.value = 0
  waveHeights.value = Array(16).fill(20)
  transcriptText.value = ''
  emit('cancel')
}

const discardRecording = () => {
  audioBlob.value = null
  audioDuration.value = 0
  audioLabel.value = '录音'
}

const triggerUpload = () => {
  fileInputRef.value?.click()
}

const handleFileChange = (e) => {
  const file = e.target.files?.[0]
  if (!file) return
  audioBlob.value = file
  audioLabel.value = '上传音频'
  audioUrl.value = URL.createObjectURL(file)
  audioDuration.value = 0
  const audio = new Audio(audioUrl.value)
  audio.onloadedmetadata = () => {
    audioDuration.value = Math.floor(audio.duration) || 0
  }
  // reset file input so same file can be selected again
  e.target.value = ''
}

const handleSend = () => {
  if (audioBlob.value) {
    emit('send', {
      type: 'voice',
      blob: audioBlob.value,
      duration: audioDuration.value,
      transcript: transcriptText.value
    })
    audioBlob.value = null
    audioDuration.value = 0
  }
}

onUnmounted(() => {
  if (recordingInterval) clearInterval(recordingInterval)
  if (mediaRecorder && mediaRecorder.state !== 'inactive') {
    mediaRecorder.stop()
  }
})
</script>

<style scoped>
.voice-input {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 140px;
  padding: 16px;
}

.recording-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  width: 100%;
}

.waveform-container {
  width: 100%;
  max-width: 300px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.waveform {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 3px;
  height: 100%;
}

.wave-bar {
  width: 4px;
  background: linear-gradient(to top, var(--color-primary), var(--color-accent));
  border-radius: 2px;
  transition: height 0.1s ease;
}

.recording-time {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-primary);
  font-variant-numeric: tabular-nums;
}

.transcript-preview {
  padding: 8px 16px;
  background: var(--color-background);
  border-radius: 16px;
}

.transcript-text {
  font-size: 14px;
  color: var(--color-text-primary);
}

.recording-actions {
  display: flex;
  gap: 12px;
}

.cancel-btn,
.send-btn {
  padding: 8px 20px;
  min-width: 80px;
}

.preview-area {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  max-width: 320px;
  padding: 12px 16px;
  background: rgba(107, 155, 122, 0.08);
  border-radius: 12px;
}

.preview-left {
  display: flex;
  align-items: center;
  gap: 12px;
  color: var(--color-primary);
}

.play-btn {
  width: 40px;
  height: 40px;
  background-color: var(--color-primary);
  color: white;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0;
}

.play-btn:hover {
  background-color: var(--color-primary);
  opacity: 0.9;
}

.preview-text {
  display: flex;
  flex-direction: column;
}

.preview-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
}

.preview-controls {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 8px 16px;
  min-width: 64px;
}

.idle-area {
  display: flex;
  align-items: center;
  justify-content: center;
}

.upload-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  color: var(--color-text-secondary);
}

.start-record-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
}
</style>
