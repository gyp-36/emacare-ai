<template>
  <div class="text-input">
    <!-- 附件预览（输入选项上方） -->
    <div v-if="imageList.length || audioUrl" class="attachments-preview">
      <!-- 图片预览 -->
      <div v-if="imageList.length" class="image-preview">
        <div v-for="(img, index) in imageList" :key="index" class="image-item">
          <img :src="img.url" :alt="img.name" />
          <el-button link class="remove-btn" @click="removeImage(index)">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </el-button>
        </div>
      </div>

      <!-- 语音预览 -->
      <div v-if="audioUrl" class="audio-preview">
        <div class="audio-player">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z" />
            <path d="M19 10v2a7 7 0 0 1-14 0v-2" />
          </svg>
          <span class="audio-name">{{ audioFile?.name || '语音消息' }}</span>
          <audio :src="audioUrl" controls class="audio-controls" />
          <el-button link class="remove-audio-btn" @click="handleAudioRemove">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18" />
              <line x1="6" y1="6" x2="18" y2="18" />
            </svg>
          </el-button>
        </div>
      </div>
    </div>

    <!-- 输入框 -->
    <div class="input-wrapper">
      <textarea
        ref="textareaRef"
        v-model="inputText"
        :placeholder="placeholder"
        rows="3"
        @keydown.enter.ctrl="handleSend"
      ></textarea>
    </div>

    <!-- 附件工具栏 -->
    <div class="attachment-toolbar">
      <!-- 左侧三个按钮 -->
      <div class="toolbar-left">
        <!-- 图片上传 -->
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
          <el-tooltip content="添加图片">
            <el-button text class="toolbar-btn toolbar-btn-image">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2" ry="2" />
                <circle cx="8.5" cy="8.5" r="1.5" />
                <polyline points="21 15 16 10 5 21" />
              </svg>
              <span v-if="imageList.length" class="badge">{{ imageList.length }}</span>
            </el-button>
          </el-tooltip>
        </el-upload>

        <!-- 表情选择 -->
        <el-popover
          placement="top"
          :width="320"
          trigger="click"
        >
          <template #reference>
            <el-button text class="toolbar-btn toolbar-btn-emoji">
              <span class="emoji-icon">😊</span>
            </el-button>
          </template>
          <div class="emoji-popover">
            <div class="emoji-navigation">
              <button class="nav-btn" @click="prevEmojiPage" :disabled="emojiPage === 0">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="15 18 9 12 15 6" />
                </svg>
              </button>
              <div class="emoji-dots">
                <span
                  v-for="(_, index) in 3"
                  :key="index"
                  :class="['dot', { active: emojiPage === index }]"
                ></span>
              </div>
              <button class="nav-btn" @click="nextEmojiPage" :disabled="emojiPage === 2">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="9 18 15 12 9 6" />
                </svg>
              </button>
            </div>
            <div class="emoji-grid">
              <button
                v-for="emoji in currentEmojis"
                :key="emoji"
                class="emoji-btn"
                @click="insertEmoji(emoji)"
              >
                {{ emoji }}
              </button>
            </div>
          </div>
        </el-popover>

        <!-- 快捷回复 -->
        <el-popover
          placement="top"
          :width="480"
          trigger="click"
        >
          <template #reference>
            <el-button text class="toolbar-btn toolbar-btn-quick">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              </svg>
            </el-button>
          </template>
          <div class="quick-replies-container">
            <div class="quick-replies-grid">
              <button
                v-for="reply in quickReplies"
                :key="reply"
                class="quick-reply-btn"
                @click="insertQuickReply(reply)"
              >
                {{ reply }}
              </button>
            </div>
          </div>
        </el-popover>
      </div>

      <!-- 右侧发送按钮 -->
      <div class="toolbar-right">
        <el-button
          type="primary"
          :loading="sending"
          :disabled="!canSend"
          @click="handleSend"
          class="send-btn"
        >
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="send-icon">
            <line x1="22" y1="2" x2="11" y2="13" />
            <polygon points="22 2 15 22 11 13 2 9 22 2" />
          </svg>
          发送
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  placeholder: {
    type: String,
    default: '输入你此刻的心情...'
  },
  sending: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['send'])

const inputText = ref('')
const imageList = ref([])
const audioFile = ref(null)
const audioUrl = ref('')
const imageUploadRef = ref()
const audioUploadRef = ref()
const textareaRef = ref()
const emojiPage = ref(0)

// 表情列表 - 96个，分3页，每页32个
const emojis = [
  // 第1页 - 开心/正面
  ['😊', '😃', '😄', '😁', '😅', '😂', '🤣', '🥰',
   '😍', '😘', '😗', '😚', '😋', '😛', '😜', '🤪',
   '😝', '🤗', '🥳', '😎', '🤩', '🥰', '😸', '😹',
   '😺', '😻', '😼', '😽', '🙀', '😿', '😾', '🤡'],
  // 第2页 - 中性/其他
  ['🤔', '😐', '😑', '😶', '🙄', '😏', '😒', '🙃',
   '😔', '😕', '🙁', '☹️', '😣', '😖', '😫', '😩',
   '😢', '😭', '😤', '😠', '😡', '🤬', '😟', '😳',
   '😱', '😨', '😰', '😥', '😓', '🤔', '😐', '😯'],
  // 第3页 - 特殊/物品
  ['🤒', '😷', '🤕', '🤢', '🤮', '🤧', '😴', '🤓',
   '🤥', '😷', '🤒', '🤐', '😈', '👿', '👹', '👺',
   '💀', '☠️', '👻', '👽', '👾', '🤖', '💩', '😺',
   '😹', '😻', '😼', '😽', '🙀', '😿', '😾', '🙈']
]

const currentEmojis = computed(() => emojis[emojiPage.value] || emojis[0])

const prevEmojiPage = () => {
  if (emojiPage.value > 0) {
    emojiPage.value--
  }
}

const nextEmojiPage = () => {
  if (emojiPage.value < 2) {
    emojiPage.value++
  }
}

// 快捷回复列表 - 12个
const quickReplies = [
  '今天心情不错',
  '有点低落',
  '工作压力好大',
  '想找人聊聊',
  '感觉好多了',
  '需要一些建议',
  '最近睡不好',
  '和家人吵架了',
  '感到有些迷茫',
  '今天很充实',
  '有点小激动',
  '感恩今天的一切'
]

const canSend = computed(() => {
  return inputText.value.trim() || imageList.value.length > 0 || audioFile.value
})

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
  if (imageUploadRef.value) {
    const uploadFiles = imageUploadRef.value.uploadFiles || []
    uploadFiles.splice(index, 1)
    imageUploadRef.value.uploadFiles = uploadFiles
  }
}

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

// 插入表情
const insertEmoji = (emoji) => {
  inputText.value += emoji
  if (textareaRef.value) {
    textareaRef.value.focus()
  }
}

// 插入快捷回复
const insertQuickReply = (reply) => {
  inputText.value = reply
  if (textareaRef.value) {
    textareaRef.value.focus()
  }
}

const handleSend = () => {
  if (!canSend.value || props.sending) return

  emit('send', {
    content: inputText.value.trim(),
    images: imageList.value.map(img => img.file),
    audio: audioFile.value
  })

  // 清空输入
  inputText.value = ''
  imageList.value = []
  audioFile.value = null
  audioUrl.value = ''
  if (imageUploadRef.value) {
    imageUploadRef.value.clearFiles()
  }
  if (audioUploadRef.value) {
    audioUploadRef.value.clearFiles()
  }
}
</script>

<style scoped>
.text-input {
  display: flex;
  flex-direction: column;
}

/* 附件预览 */
.attachments-preview {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.image-preview {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.image-item {
  position: relative;
  width: 72px;
  height: 72px;
  border-radius: 8px;
  overflow: hidden;
  border: 2px solid var(--color-border);
}

.image-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-item .remove-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  width: 24px;
  height: 24px;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s;
}

.image-item:hover .remove-btn {
  opacity: 1;
}

.audio-preview {
  background: rgba(107, 155, 122, 0.08);
  border-radius: 8px;
  padding: 8px 12px;
}

.audio-player {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--color-primary);
}

.audio-name {
  font-size: 13px;
  color: var(--color-text-secondary);
  max-width: 80px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.audio-controls {
  height: 28px;
  max-width: 140px;
  flex: 1;
}

.remove-audio-btn {
  color: var(--color-text-secondary);
  padding: 4px;
}

.remove-audio-btn:hover {
  color: var(--color-accent);
}

/* 输入框 */
.input-wrapper textarea {
  width: 100%;
  height: 96px;
  max-height: 96px;
  padding: 12px 16px;
  border: none;
  font-size: 16px;
  resize: none;
  font-family: inherit;
  background-color: transparent;
  overflow-y: auto;
  line-height: 1.5;
  box-sizing: border-box;
  transition: background-color 0.3s;
}

.input-wrapper textarea:focus {
  outline: none;
  background-color: rgba(107, 155, 122, 0.03);
}

.input-wrapper textarea::-webkit-scrollbar {
  width: 6px;
}

.input-wrapper textarea::-webkit-scrollbar-track {
  background: transparent;
}

.input-wrapper textarea::-webkit-scrollbar-thumb {
  background-color: rgba(107, 155, 122, 0.3);
  border-radius: 3px;
}

.input-wrapper textarea::-webkit-scrollbar-thumb:hover {
  background-color: rgba(107, 155, 122, 0.5);
}

/* 工具栏 */
.attachment-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 16px;
}

.toolbar-left {
  display: flex;
  gap: 8px;
  align-items: center;
}

.toolbar-right {
  display: flex;
}

.toolbar-btn {
  position: relative;
  padding: 8px;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s ease;
}

.toolbar-btn-image {
  background-color: rgba(107, 155, 122, 0.1);
  color: #6B9B7A;
}

.toolbar-btn-image:hover {
  background-color: rgba(107, 155, 122, 0.2);
}

.toolbar-btn-emoji {
  background-color: rgba(232, 168, 124, 0.1);
  color: #E8A87C;
}

.toolbar-btn-emoji:hover {
  background-color: rgba(232, 168, 124, 0.2);
}

.toolbar-btn-quick {
  background-color: rgba(99, 110, 114, 0.1);
  color: #636E72;
}

.toolbar-btn-quick:hover {
  background-color: rgba(99, 110, 114, 0.2);
}

.emoji-icon {
  font-size: 22px;
  line-height: 1;
}

.badge {
  position: absolute;
  top: 2px;
  right: 2px;
  min-width: 16px;
  height: 16px;
  background-color: var(--color-accent);
  color: white;
  font-size: 10px;
  font-weight: 600;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 4px;
}

.send-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.send-icon {
  stroke-width: 2.5;
}

/* 表情弹窗 */
.emoji-popover {
  padding: 4px 0;
}

.emoji-navigation {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--color-border);
}

.nav-btn {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 1px solid var(--color-border);
  background: var(--color-background);
  color: var(--color-text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.15s ease;
}

.nav-btn:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.nav-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.emoji-dots {
  display: flex;
  gap: 8px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-border);
  transition: all 0.15s ease;
}

.dot.active {
  background: var(--color-primary);
  width: 20px;
  border-radius: 4px;
}

/* 表情网格 - 8列 */
.emoji-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 2px;
}

.emoji-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  background: transparent;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: background-color 0.15s ease;
  padding: 0;
}

.emoji-btn:hover {
  background-color: rgba(107, 155, 122, 0.15);
}

/* 快捷回复容器 */
.quick-replies-container {
  padding: 4px 0;
}

/* 快捷回复网格 - 4列横向布局 */
.quick-replies-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.quick-reply-btn {
  padding: 10px 12px;
  background-color: var(--color-background);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-button);
  font-size: 13px;
  color: var(--color-text-primary);
  text-align: center;
  cursor: pointer;
  transition: all 0.15s ease;
  /* 完整显示文本 */
  white-space: normal;
  overflow: visible;
  text-overflow: clip;
  word-break: break-word;
  min-height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-reply-btn:hover {
  background-color: rgba(107, 155, 122, 0.08);
  border-color: var(--color-primary);
  color: var(--color-primary);
}
</style>
