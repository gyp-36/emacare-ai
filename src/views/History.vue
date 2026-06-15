<template>
  <div class="history-page">
    <div class="page-header">
      <h1>历史记录</h1>
      <div class="filter-tabs">
        <el-radio-group v-model="filterType">
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 周概览 -->
    <div class="week-overview">
      <div class="overview-header">
        <span class="overview-icon">📊</span>
        <h3>本周情绪概览</h3>
      </div>

      <div class="week-days">
        <div
          v-for="day in weekDays"
          :key="day.label"
          class="day-item"
          :class="{ 'is-today': day.isToday }"
        >
          <span class="day-label">{{ day.label }}</span>
          <span class="day-emoji">{{ day.emoji }}</span>
          <span class="day-count">{{ day.count }}次</span>
        </div>
      </div>

      <p class="overview-note">{{ overviewNote }}</p>
    </div>

    <!-- 历史列表 -->
    <div class="history-list">
      <div
        v-for="record in historyList"
        :key="record.id"
        class="history-item"
      >
        <div class="timeline-marker"></div>
        <div class="item-content-wrapper">
          <div class="item-header">
            <span class="item-time">{{ record.time }}</span>
            <EmotionTag :level="record.riskLevel" />
          </div>

          <div class="item-emotion">
            <span class="emotion-emoji">{{ record.emoji }}</span>
            <span class="emotion-label">{{ record.emotion }}</span>
          </div>

          <p class="item-content">{{ record.content }}</p>

          <el-button link class="item-detail-btn">
            查看详情
            <span class="arrow">→</span>
          </el-button>
        </div>
      </div>
    </div>

    <!-- 加载更多 -->
    <div v-if="historyList.length" class="load-more">
      <el-button :loading="loading" @click="loadMore">
        加载更多
      </el-button>
    </div>

    <!-- 空状态 -->
    <div v-if="!historyList.length && !loading" class="empty-state">
      <div class="empty-icon">📅</div>
      <h2>还没有记录</h2>
      <p>开始你的第一次情绪记录吧</p>
      <el-button type="primary" @click="$router.push('/')">
        去记录
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import EmotionTag from '@/components/EmotionTag.vue'

const filterType = ref('week')
const loading = ref(false)

// 模拟周概览数据
const weekDays = ref([
  { label: 'Mon', emoji: '😊', count: 2, isToday: false },
  { label: 'Tue', emoji: '😐', count: 3, isToday: false },
  { label: 'Wed', emoji: '😰', count: 1, isToday: false },
  { label: 'Thu', emoji: '😢', count: 1, isToday: false },
  { label: 'Fri', emoji: '😊', count: 4, isToday: false },
  { label: 'Sat', emoji: '😃', count: 2, isToday: true },
  { label: 'Sun', emoji: '😊', count: 3, isToday: false }
])

const overviewNote = computed(() => {
  return '本周整体状态良好，周三有小波动'
})

// 模拟历史记录数据
const historyList = ref([
  {
    id: 1,
    time: '6月15日 14:30',
    emotion: '焦虑',
    emoji: '😰',
    riskLevel: 'MEDIUM',
    content: '今天工作压力有点大，领导安排了很多任务...'
  },
  {
    id: 2,
    time: '6月14日 09:15',
    emotion: '平静',
    emoji: '😌',
    riskLevel: 'LOW',
    content: '周末和朋友聚会很开心'
  },
  {
    id: 3,
    time: '6月13日 20:45',
    emotion: '开心',
    emoji: '😄',
    riskLevel: 'LOW',
    content: '看了一部很棒的电影，心情很好'
  },
  {
    id: 4,
    time: '6月12日 18:20',
    emotion: '疲惫',
    emoji: '😔',
    riskLevel: 'LOW',
    content: '连续加班三天，身体有点疲惫'
  },
  {
    id: 5,
    time: '6月11日 22:00',
    emotion: '平静',
    emoji: '😌',
    riskLevel: 'LOW',
    content: '睡前冥想了一会儿，感觉很放松'
  }
])

const loadMore = () => {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 1000)
}
</script>

<style scoped>
.history-page {
  padding: var(--spacing-page);
  max-width: 800px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-unit);
}

.page-header h1 {
  font-size: var(--font-size-h1);
  color: var(--color-text-primary);
  font-weight: 600;
  margin: 0;
}

.filter-tabs :deep(.el-radio-button__inner) {
  border-radius: var(--radius-button);
  border: 1px solid var(--color-border);
  background: var(--color-surface);
  color: var(--color-text-secondary);
}

.filter-tabs :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  color: white;
}

/* 周概览卡片 */
.week-overview {
  background: var(--color-surface);
  border-radius: var(--radius-card);
  padding: var(--spacing-unit);
  box-shadow: var(--shadow-card);
  margin-bottom: var(--spacing-unit);
}

.overview-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.overview-icon {
  font-size: 20px;
}

.overview-header h3 {
  margin: 0;
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  font-weight: 500;
}

.week-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.day-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  background: var(--color-sidebar);
  border-radius: var(--radius-button);
  transition: all 0.2s ease;
}

.day-item.is-today {
  background: rgba(107, 155, 122, 0.12);
  border: 2px solid var(--color-primary);
}

.day-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-card);
}

.day-label {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
  margin-bottom: 4px;
}

.day-emoji {
  font-size: 28px;
  margin-bottom: 4px;
}

.day-count {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.overview-note {
  text-align: center;
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  margin: 0;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
}

/* 历史列表 */
.history-list {
  position: relative;
  padding-left: 24px;
}

.history-list::before {
  content: '';
  position: absolute;
  left: 7px;
  top: 0;
  bottom: 0;
  width: 2px;
  background: linear-gradient(
    to bottom,
    var(--color-primary),
    var(--color-accent)
  );
  border-radius: 1px;
}

.history-item {
  position: relative;
  background: var(--color-surface);
  border-radius: var(--radius-card);
  padding: 20px;
  margin-bottom: 16px;
  box-shadow: var(--shadow-card);
  transition: all 0.2s ease;
}

.history-item:hover {
  box-shadow: var(--shadow-hover);
  transform: translateX(4px);
}

.timeline-marker {
  position: absolute;
  left: -21px;
  top: 24px;
  width: 12px;
  height: 12px;
  background: var(--color-primary);
  border-radius: 50%;
  border: 3px solid var(--color-background);
  box-shadow: 0 0 0 2px var(--color-primary);
}

.item-content-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.item-time {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
}

.item-emotion {
  display: flex;
  align-items: center;
  gap: 8px;
}

.emotion-emoji {
  font-size: 24px;
}

.emotion-label {
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  font-weight: 500;
}

.item-content {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-detail-btn {
  align-self: flex-start;
  color: var(--color-primary);
  font-size: var(--font-size-small);
  padding: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.item-detail-btn:hover {
  color: var(--color-accent);
}

.item-detail-btn .arrow {
  transition: transform 0.2s ease;
}

.item-detail-btn:hover .arrow {
  transform: translateX(4px);
}

/* 加载更多 */
.load-more {
  text-align: center;
  padding: var(--spacing-unit) 0;
}

.load-more :deep(.el-button) {
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
  background: var(--color-surface);
}

.load-more :deep(.el-button:hover) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 64px 24px;
  background: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.empty-state h2 {
  font-size: var(--font-size-h2);
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: var(--font-size-body);
  color: var(--color-text-secondary);
  margin: 0 0 24px 0;
}

.empty-state :deep(.el-button) {
  background: var(--color-primary);
  border-color: var(--color-primary);
  padding: 12px 32px;
  border-radius: var(--radius-button);
}

.empty-state :deep(.el-button:hover) {
  background: #5a8a69;
  border-color: #5a8a69;
}

/* 响应式适配 */
@media (max-width: 640px) {
  .history-page {
    padding: 16px;
  }

  .page-header {
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .week-days {
    grid-template-columns: repeat(4, 1fr);
  }

  .history-list {
    padding-left: 20px;
  }

  .timeline-marker {
    left: -17px;
  }
}
</style>
</template>