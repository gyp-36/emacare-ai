<template>
  <div class="quick-actions">
    <!-- 情绪标签 -->
    <div class="action-section">
      <h3 class="section-title">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="12" cy="12" r="10" />
          <path d="M8 14s1.5 2 4 2 4-2 4-2" />
          <line x1="9" y1="9" x2="9.01" y2="9" />
          <line x1="15" y1="9" x2="15.01" y2="9" />
        </svg>
        常用情绪
      </h3>
      <div class="emotion-tags">
        <button
          v-for="emotion in emotionTags"
          :key="emotion.label"
          class="emotion-tag"
          :style="{ '--tag-color': emotion.color }"
          @click="handleEmotionClick(emotion)"
        >
          <span class="tag-emoji">{{ emotion.emoji }}</span>
          <span class="tag-label">{{ emotion.label }}</span>
        </button>
      </div>
    </div>

    <!-- 快捷回复 -->
    <div class="action-section">
      <h3 class="section-title">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
        </svg>
        快捷回复
      </h3>
      <div class="quick-replies">
        <button
          v-for="reply in quickReplies"
          :key="reply"
          class="quick-reply-btn"
          @click="handleReplyClick(reply)"
        >
          {{ reply }}
        </button>
      </div>
    </div>

    <!-- 情绪趋势 -->
    <div class="action-section">
      <h3 class="section-title">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="22 12 18 12 15 21 9 3 6 12 2 12" />
        </svg>
        今日情绪
      </h3>
      <div class="mood-summary">
        <div class="mood-chart">
          <div
            v-for="(item, index) in moodData"
            :key="index"
            class="mood-bar-container"
          >
            <div
              class="mood-bar"
              :style="{
                height: item.value + '%',
                backgroundColor: item.color
              }"
            ></div>
            <span class="mood-time">{{ item.time }}</span>
          </div>
        </div>
        <div class="mood-stats">
          <div class="stat-item">
            <span class="stat-value">{{ todayStats.count }}</span>
            <span class="stat-label">对话次数</span>
          </div>
          <div class="stat-item">
            <span class="stat-value">
              <span class="stat-emoji">{{ todayStats.dominantEmoji }}</span>
            </span>
            <span class="stat-label">主要情绪</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 帮助提示 -->
    <div class="help-tip">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10" />
        <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3" />
        <line x1="12" y1="17" x2="12.01" y2="17" />
      </svg>
      <span>点击表情标签可快速记录情绪</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useConversationStore } from '@/stores/conversation'

const emit = defineEmits(['quickReply', 'emotionSelect'])

// 情绪标签配置
const emotionTags = [
  { emoji: '😊', label: '开心', color: '#6B9B7A' },
  { emoji: '😢', label: '悲伤', color: '#636E72' },
  { emoji: '😠', label: '愤怒', color: '#E57373' },
  { emoji: '😰', label: '焦虑', color: '#E8A87C' },
  { emoji: '😌', label: '平静', color: '#81C784' },
  { emoji: '😴', label: '疲惫', color: '#90A4AE' }
]

// 快捷回复
const quickReplies = [
  '今天心情不错',
  '有点低落',
  '工作压力好大',
  '想找人聊聊',
  '感觉好多了',
  '需要一些建议'
]

// 模拟情绪数据
const moodData = [
  { time: '早', value: 60, color: '#6B9B7A' },
  { time: '中', value: 45, color: '#E8A87C' },
  { time: '下', value: 70, color: '#6B9B7A' },
  { time: '晚', value: 55, color: '#81C784' }
]

const todayStats = computed(() => ({
  count: moodData.length * 2,
  dominantEmoji: '😊'
}))

// 处理情绪点击
const handleEmotionClick = (emotion) => {
  emit('emotionSelect', emotion)
}

// 处理快捷回复点击
const handleReplyClick = (reply) => {
  emit('quickReply', reply)
}
</script>

<style scoped>
.quick-actions {
  padding: var(--spacing-unit);
  display: flex;
  flex-direction: column;
  gap: 24px;
  height: 100%;
  overflow-y: auto;
}

.action-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.section-title svg {
  color: var(--color-primary);
}

.emotion-tags {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
}

.emotion-tag {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 12px 8px;
  background-color: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  cursor: pointer;
  transition: all 0.15s ease;
}

.emotion-tag:hover {
  border-color: var(--tag-color);
  background-color: color-mix(in srgb, var(--tag-color) 8%, transparent);
  transform: translateY(-2px);
}

.tag-emoji {
  font-size: 24px;
}

.tag-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.quick-replies {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.quick-reply-btn {
  padding: 12px 16px;
  background-color: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-button);
  font-size: 14px;
  color: var(--color-text-primary);
  text-align: left;
  cursor: pointer;
  transition: all 0.15s ease;
}

.quick-reply-btn:hover {
  background-color: rgba(107, 155, 122, 0.08);
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.mood-summary {
  background-color: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-card);
  padding: 16px;
}

.mood-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 80px;
  gap: 8px;
  margin-bottom: 16px;
}

.mood-bar-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  height: 100%;
}

.mood-bar {
  width: 100%;
  max-width: 24px;
  border-radius: 4px 4px 0 0;
  transition: height 0.3s ease;
}

.mood-time {
  font-size: 10px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.mood-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.stat-emoji {
  font-size: 24px;
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.help-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background-color: rgba(107, 155, 122, 0.08);
  border-radius: var(--radius-card);
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: auto;
}

.help-tip svg {
  flex-shrink: 0;
  color: var(--color-primary);
}

/* 滚动条 */
.quick-actions::-webkit-scrollbar {
  width: 4px;
}

.quick-actions::-webkit-scrollbar-track {
  background: transparent;
}

.quick-actions::-webkit-scrollbar-thumb {
  background-color: rgba(107, 155, 122, 0.3);
  border-radius: 2px;
}

/* 移动端隐藏 */
@media (max-width: 1024px) {
  .quick-actions {
    display: none;
  }
}
</style>
