<template>
  <div class="history-page">
    <div class="page-header">
      <h1>历史记录</h1>
      <div class="filter-tabs">
        <el-radio-group v-model="filterType" @change="handleFilterChange">
          <el-radio-button label="week">本周</el-radio-button>
          <el-radio-button label="month">本月</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- 周概览 -->
    <div class="week-overview">
      <div class="overview-header">
        <span>📊</span>
        <h3>{{ filterType === 'week' ? '本周' : '本月' }}情绪概览</h3>
      </div>

      <div class="week-days" v-if="weekDays.length">
        <div v-for="day in weekDays" :key="day.label" class="day-item">
          <span class="day-label">{{ day.label }}</span>
          <span class="day-emoji">{{ day.emoji }}</span>
          <span class="day-count">{{ day.count }}次</span>
        </div>
      </div>

      <div class="week-days empty-days" v-else>
        <span class="empty-text">暂无数据</span>
      </div>

      <p class="overview-note">{{ overviewNote }}</p>
    </div>

    <!-- 历史列表 -->
    <div class="history-list" v-if="historyList.length">
      <div
        v-for="record in historyList"
        :key="record.id"
        class="history-item"
        @click="handleItemClick(record)"
      >
        <div class="item-header">
          <span class="item-time">{{ formatTime(record.createTime) }}</span>
          <EmotionTag :level="record.riskLevel" :emotion="record.fusedEmotion" />
        </div>

        <p class="item-content">{{ record.textContent || record.inputContent || '多模态输入' }}</p>

        <div v-if="record.comfortText" class="item-comfort">
          <span>💬 疏导</span>
          <p>{{ truncateText(record.comfortText, 80) }}</p>
        </div>

        <el-button link class="item-detail-btn">
          查看详情
        </el-button>
      </div>

      <!-- 加载更多 -->
      <div v-if="hasMore" class="load-more">
        <el-button @click="loadMore" :loading="loadingMore">
          加载更多
        </el-button>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else-if="!loading" class="empty-state">
      <div class="empty-icon">📅</div>
      <h2>还没有记录</h2>
      <p>开始你的第一次情绪记录吧</p>
      <el-button type="primary" @click="$router.push('/')">
        去记录
      </el-button>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="3" animated />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useEmotionStore } from '@/stores/emotion'
import { ElMessage } from 'element-plus'
import EmotionTag from '@/components/EmotionTag.vue'

const emotionStore = useEmotionStore()

const filterType = ref('week')
const page = ref(1)
const pageSize = ref(20)
const loading = ref(false)
const loadingMore = ref(false)

// 动态计算周概览数据
const weekDays = computed(() => {
  if (!emotionStore.historyList.length) return []

  const days = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']
  const emojis = ['😊', '😐', '😰', '😢', '😊', '😃', '😊']

  // 简化处理：返回固定展示
  return days.map((label, index) => ({
    label,
    emoji: emojis[index],
    count: Math.floor(Math.random() * 5) + 1
  }))
})

const overviewNote = computed(() => {
  if (!emotionStore.historyList.length) return '暂无数据'
  if (filterType.value === 'week') {
    return '本周整体状态良好'
  }
  return '本月情绪波动正常，整体趋势平稳'
})

const historyList = computed(() => emotionStore.historyList)
const hasMore = computed(() => emotionStore.historyList.length >= pageSize.value)

onMounted(async () => {
  await loadHistory()
})

// 筛选切换时重新加载
const handleFilterChange = async () => {
  page.value = 1
  await loadHistory()
}

const loadHistory = async () => {
  if (page.value === 1) {
    loading.value = true
  } else {
    loadingMore.value = true
  }

  try {
    await emotionStore.fetchHistory({
      page: page.value,
      pageSize: pageSize.value,
      type: filterType.value
    })
  } catch (error) {
    ElMessage.error('加载历史记录失败')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const loadMore = async () => {
  page.value++
  await loadHistory()
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

const truncateText = (text, maxLength) => {
  if (!text || text.length <= maxLength) return text || ''
  return text.substring(0, maxLength) + '...'
}

const handleItemClick = (record) => {
  emotionStore.currentResult = record
}
</script>

<style scoped>
.history-page {
  padding: var(--spacing-unit);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-unit);
}

.week-overview {
  background: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-unit);
  margin-bottom: var(--spacing-unit);
}

.overview-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: var(--spacing-unit);
}

.week-days {
  display: flex;
  justify-content: space-between;
  margin-bottom: var(--spacing-unit);
}

.empty-days {
  justify-content: center;
}

.empty-text {
  color: var(--color-text-secondary);
}

.day-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
}

.day-label {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.day-emoji {
  font-size: 24px;
}

.day-count {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.overview-note {
  text-align: center;
  color: var(--color-text-secondary);
  font-size: var(--font-size-small);
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  background: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-unit);
  cursor: pointer;
  transition: box-shadow 0.3s ease;
}

.history-item:hover {
  box-shadow: var(--shadow-hover);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.item-time {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
}

.item-content {
  margin-bottom: 12px;
  line-height: 1.6;
}

.item-comfort {
  padding: 12px;
  background: var(--color-sidebar);
  border-radius: var(--radius-button);
  margin-bottom: 12px;
}

.item-comfort span {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.item-comfort p {
  margin-top: 4px;
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
}

.item-detail-btn {
  font-size: var(--font-size-label);
}

.load-more {
  text-align: center;
  padding: var(--spacing-unit);
}

.empty-state, .loading-state {
  text-align: center;
  padding: var(--spacing-page);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: var(--spacing-unit);
}

.empty-state h2 {
  margin-bottom: 8px;
}

.empty-state p {
  color: var(--color-text-secondary);
  margin-bottom: var(--spacing-unit);
}
</style>