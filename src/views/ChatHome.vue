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

      <!-- 聊天面板(消息 + 输入) -->
      <ChatPanel :sending="sending" @send="handleSend" @cancel="handleCancel" />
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
import { uploadFaceImage, uploadVoiceAudio } from '@/api/conversation'
import ConversationSidebar from '@/components/chat/ConversationSidebar.vue'
import ChatPanel from '@/components/chat/ChatPanel.vue'

const conversationStore = useConversationStore()
const sending = ref(false)

// 分析对话框
const showAnalyzeDialog = ref(false)
const dateRange = ref([])
const analyzing = ref(false)

// 手动分析
const handleManualAnalyze = async () => {
  if (!dateRange.value || dateRange.value.length < 2) {
    ElMessage.warning('请选择时间范围')
    return
  }

  analyzing.value = true

  try {
    const [startTime, endTime] = dateRange.value
    const conversationId = conversationStore.currentConversation?.id
    const success = await conversationStore.triggerManualAnalyze(startTime, endTime, conversationId)

    if (success) {
      ElMessage.success('分析完成，已生成报告')
      showAnalyzeDialog.value = false
      dateRange.value = []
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
    if (data.type === 'voice') {
      let voiceAttachmentId = null
      let voiceData = null
      if (data.blob) {
        try {
          const convId = conversationStore.currentConversation?.id
          if (convId) {
            try {
              voiceData = await audioToWavBase64(data.blob)
              console.log('[WAV] 转换成功, 长度=', voiceData.length)
            } catch (e) {
              console.error('[WAV] 转换失败:', e)
              voiceData = await blobToBase64(data.blob)
            }
            const uploadResult = await uploadVoiceAudio(data.blob, convId)
            voiceAttachmentId = uploadResult?.id
          }
        } catch (e) {
          console.error('语音上传失败:', e)
        }
      }
      await conversationStore.sendMessage({
        contentType: 2,
        textContent: data.transcript || '',
        voiceAttachmentId,
        voiceData,
        role: 1,
        attachments: data.blob ? { audio: URL.createObjectURL(data.blob) } : {}
      })
    } else if (data.type === 'expression') {
      let faceAttachmentId = null
      let faceData = null
      // 先上传图片获取 attachmentId，同时获取 base64 用于分析
      if (data.image) {
        try {
          const convId = conversationStore.currentConversation?.id
          if (convId) {
            // 获取 blob
            const blob = await blobUrlToBlob(data.image)
            // 获取 base64 用于 AI 分析（必须在上传前获取，因为 blob URL 只能使用一次）
            faceData = await blobToBase64(blob)
            // 上传到 MinIO（用于持久化）
            const uploadResult = await uploadFaceImage(blob, convId)
            faceAttachmentId = uploadResult?.id
          }
        } catch (e) {
          console.error('表情图片上传失败:', e)
        }
      }
      console.log('[DEBUG] faceData:', faceData, 'faceAttachmentId:', faceAttachmentId)
      await conversationStore.sendMessage({
        contentType: 3,
        textContent: data.emotionResult?.label ? `[表情识别: ${data.emotionResult.label}]` : '',
        faceAttachmentId,
        faceData,
        role: 1,
        attachments: {
          expression: data.emotionResult,
          expressionImage: data.image
        }
      })
    } else {
      await conversationStore.sendMessage({
        contentType: 1,
        textContent: data.content || '',
        role: 1,
        attachments: {
          ...(data.images?.length ? { images: data.images } : {}),
          ...(data.audio ? { audio: data.audio } : {})
        }
      })
    }
  } finally {
    sending.value = false
  }
}

// 将 webm/opus Blob 转换为 WAV PCM 16kHz Base64（供 AI 语音分析）
const audioToWavBase64 = async (blob) => {
  const arrayBuffer = await blob.arrayBuffer()
  const audioContext = new AudioContext()
  let audioBuffer
  try {
    audioBuffer = await audioContext.decodeAudioData(arrayBuffer)
  } finally {
    await audioContext.close()
  }

  const targetSampleRate = 16000
  let pcmBuffer
  if (audioBuffer.sampleRate === targetSampleRate && audioBuffer.numberOfChannels === 1) {
    pcmBuffer = audioBuffer
  } else {
    // 重采样到 16kHz mono
    const offlineCtx = new OfflineAudioContext(
      1,
      Math.ceil(audioBuffer.duration * targetSampleRate),
      targetSampleRate
    )
    const source = offlineCtx.createBufferSource()
    source.buffer = audioBuffer
    source.connect(offlineCtx.destination)
    pcmBuffer = await offlineCtx.startRendering()
    // OfflineAudioContext 无需手动 close，会自动关闭
  }

  // 验证 WAV 数据是否有效
  const wavBase64 = encodeWavBase64(pcmBuffer)
  console.log('[WAV] samples=' + pcmBuffer.length + ', sampleRate=' + pcmBuffer.sampleRate + ', base64长度=' + wavBase64.length)
  return wavBase64
}

// AudioBuffer -> WAV PCM 16kHz Base64（无 data URI 前缀）
const encodeWavBase64 = (audioBuffer) => {
  const numChannels = 1
  const sampleRate = audioBuffer.sampleRate
  const bitDepth = 16
  const samples = audioBuffer.length
  const dataSize = samples * numChannels * (bitDepth / 8)
  const buffer = new ArrayBuffer(44 + dataSize)
  const view = new DataView(buffer)

  // RIFF header
  writeString(view, 0, 'RIFF')
  view.setUint32(4, 36 + dataSize, true)
  writeString(view, 8, 'WAVE')
  // fmt chunk
  writeString(view, 12, 'fmt ')
  view.setUint32(16, 16, true)
  view.setUint16(20, 1, true)
  view.setUint16(22, numChannels, true)
  view.setUint32(24, sampleRate, true)
  view.setUint32(28, sampleRate * numChannels * (bitDepth / 8), true)
  view.setUint16(32, numChannels * (bitDepth / 8), true)
  view.setUint16(34, bitDepth, true)
  // data chunk
  writeString(view, 36, 'data')
  view.setUint32(40, dataSize, true)
  // PCM data: 取左声道或单声道
  const offset = 44
  const channelData = audioBuffer.numberOfChannels > 1
    ? audioBuffer.getChannelData(0)
    : audioBuffer.getChannelData(0)
  for (let i = 0; i < samples; i++) {
    const s = Math.max(-1, Math.min(1, channelData[i]))
    view.setInt16(offset + i * 2, s < 0 ? s * 0x8000 : s * 0x7FFF, true)
  }

  const bytes = new Uint8Array(buffer)
  let binary = ''
  for (let i = 0; i < bytes.length; i++) {
    binary += String.fromCharCode(bytes[i])
  }
  return btoa(binary)
}

const writeString = (view, offset, string) => {
  for (let i = 0; i < string.length; i++) {
    view.setUint8(offset + i, string.charCodeAt(i))
  }
}

// Blob -> 纯 base64（去掉 data:...;base64, 前缀，符合后端 voiceData 期望）
const blobToBase64 = (blob) => new Promise((resolve, reject) => {
  const reader = new FileReader()
  reader.onload = () => {
    const result = reader.result || ''
    const idx = String(result).indexOf(',')
    resolve(idx >= 0 ? String(result).slice(idx + 1) : String(result))
  }
  reader.onerror = () => reject(reader.error)
  reader.readAsDataURL(blob)
})

// dataURL -> 纯 base64
const dataUrlToBase64 = (dataUrl) => {
  if (!dataUrl) return null
  const idx = dataUrl.indexOf(',')
  return idx >= 0 ? dataUrl.slice(idx + 1) : dataUrl
}

// blob URL 或 data URL -> Blob (用于上传)
const blobUrlToBlob = async (url) => {
  if (!url) return null
  // blob URL 格式: blob:http://localhost:3000/uuid
  if (url.startsWith('blob:')) {
    const response = await fetch(url)
    return await response.blob()
  }
  // data URL 格式: data:image/jpeg;base64,xxxx
  const arr = url.split(',')
  const mime = arr[0].match(/:(.*?);/)?.[1] || 'image/jpeg'
  const bstr = atob(arr[1])
  let n = bstr.length
  const u8arr = new Uint8Array(n)
  while (n--) {
    u8arr[n] = bstr.charCodeAt(n)
  }
  return new Blob([u8arr], { type: mime })
}

// 取消
const handleCancel = (error) => {
  if (error) {
    ElMessage.error(error)
  }
}

// 清空对话 → 进入选择模式
const clearConversation = () => {
  conversationStore.clearConversation()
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
