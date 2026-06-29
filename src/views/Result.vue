<template>
  <div class="result-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-text">
        <h1 class="page-title">小E的分析记录</h1>
        <p class="page-subtitle">
          共 {{ totalReports }} 份报告 · 第 {{ currentPage }} / {{ Math.ceil(totalReports / pageSize) || 1 }} 页
        </p>
      </div>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <div class="search-conditions">
        <el-select v-model="filterType" placeholder="报告类型" clearable @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="周报" :value="1" />
          <el-option label="月报" :value="2" />
        </el-select>
        <el-input
          v-model="searchForm.keyword"
          placeholder="关键词搜索"
          clearable
          @keyup.enter="handleSearch"
          class="keyword-input"
        />
        <el-date-picker
          v-model="searchForm.periodStart"
          type="date"
          placeholder="周期开始"
          value-format="YYYY-MM-DD"
          clearable
          class="date-picker"
        />
        <span class="date-separator">至</span>
        <el-date-picker
          v-model="searchForm.periodEnd"
          type="date"
          placeholder="周期结束"
          value-format="YYYY-MM-DD"
          clearable
          class="date-picker"
        />
        <el-date-picker
          v-model="searchForm.createTime"
          type="date"
          placeholder="创建时间"
          value-format="YYYY-MM-DD"
          clearable
          class="date-picker"
        />
      </div>
      <div class="search-actions">
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </div>

    <!-- 加载态 -->
    <div v-if="loading" class="skeleton-list">
      <el-skeleton v-for="i in 4" :key="i" class="skeleton-card" :rows="1" animated />
    </div>

    <!-- 卡片列表 -->
    <div
      v-else-if="reports.length > 0"
      class="report-list"
    >
      <div
        v-for="(report, index) in reports"
        :key="report.id"
        class="report-card horizontal"
        :style="{ animationDelay: `${index * 30}ms` }"
      >
        <span
          class="risk-dot"
          :class="getRiskDotClass(report)"
          aria-hidden="true"
        ></span>
        <span class="type-label">{{ getTypeLabel(report.type) }}</span>
        <span class="period">{{ formatPeriod(report) }}</span>
        <span class="divider">|</span>
        <span class="dominant-emotion">{{ getDominantEmotion(report) }}</span>
        <span class="trend-snippet">{{ getTrendSnippet(report) }}</span>
        <span class="create-time">{{ formatRelativeTime(report.createTime) }}</span>
        <el-button class="detail-btn" @click.stop="openDetail(report)">查看详情</el-button>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="!loading && totalReports > pageSize" class="pagination-wrap">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[8, 16, 24]"
        :total="totalReports"
        layout="total, sizes, prev, pager, next"
        background
        @current-change="handlePageChange"
        @size-change="handleSizeChange"
      />
    </div>

    <!-- 空状态 -->
    <div v-if="!loading && reports.length === 0" class="empty-state">
      <div class="empty-icon" aria-hidden="true"></div>
      <h2>暂无分析记录</h2>
      <p>系统将在周期结束后自动生成报告</p>
      <div class="empty-actions">
        <el-button type="primary" @click="$router.push('/')">
          去记录
        </el-button>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog
      v-model="detailVisible"
      :width="dialogWidth"
      top="8vh"
      align-center
      destroy-on-close
      :show-close="!detailLoading"
      :close-on-click-modal="!detailLoading"
      :aria-label="dialogAriaLabel"
      class="report-dialog"
    >
      <template #header>
        <div class="dialog-header">
          <span class="dialog-type">{{ getTypeLabel(detailReport?.type) }}</span>
          <span class="dialog-period">{{ formatPeriod(detailReport) }}</span>
        </div>
      </template>

      <div v-if="detailLoading" class="dialog-skeleton">
        <el-skeleton :rows="5" animated />
      </div>

      <div v-else-if="detailReport" class="dialog-body">
        <div class="dialog-columns">
          <!-- Left Column -->
          <div class="column-left">
            <!-- 本期主要情绪 -->
            <section class="detail-section">
              <h3 class="section-title">本期主要情绪</h3>
              <div class="emotion-stats">
                <div class="stats-header">
                  <div class="emotion-main">
                    <span class="emotion-name">{{ getDominantEmotion(detailReport) }}</span>
                    <EmotionTag :level="getRiskLevel(detailReport)" />
                  </div>
                  <span class="stat-total">{{ getEmotionSummaryField(detailReport, 'totalMessages') }} 条记录</span>
                </div>

                <div class="risk-bar">
                  <div
                    class="risk-fill"
                    :class="getRiskClass(getRiskLevel(detailReport))"
                    :style="{ width: getRiskScore(detailReport) + '%' }"
                  ></div>
                </div>

                <div class="stats-row">
                  <div class="stat-item">
                    <span class="stat-label">风险评分</span>
                    <span class="stat-value">{{ getRiskScore(detailReport) }}</span>
                  </div>
                  <div class="stat-item">
                    <span class="stat-label">置信度</span>
                    <span class="stat-value">{{ formatConfidence(getEmotionSummaryField(detailReport, 'analysisConfidence')) }}</span>
                  </div>
                </div>
              </div>
            </section>

            <!-- 情绪分布 -->
            <section
              v-if="hasEmotionDistribution(detailReport)"
              class="detail-section"
            >
              <h3 class="section-title">情绪分布</h3>
              <ul class="distribution-list">
                <li
                  v-for="item in getEmotionDistribution(detailReport)"
                  :key="item.label"
                  class="distribution-item"
                >
                  <span class="distribution-label">{{ item.label }}</span>
                  <span class="distribution-bar">
                    <span
                      class="distribution-fill"
                      :style="{ width: item.percent + '%' }"
                    ></span>
                  </span>
                  <span class="distribution-value">{{ item.percent }}%</span>
                </li>
              </ul>
            </section>

            <!-- 情绪趋势 -->
            <section v-if="detailReport.trendAnalysis" class="detail-section">
              <h3 class="section-title">情绪趋势</h3>
              <p class="section-text">{{ detailReport.trendAnalysis }}</p>
            </section>

            <!-- 关注点 -->
            <section
              v-if="hasAttentionPoints(detailReport)"
              class="detail-section"
            >
              <h3 class="section-title">关注点</h3>
              <ul class="attention-list">
                <li
                  v-for="(point, i) in getAttentionPoints(detailReport)"
                  :key="i"
                  class="attention-item"
                >
                  <span class="attention-dot" aria-hidden="true"></span>
                  <span class="attention-text">{{ point }}</span>
                </li>
              </ul>
            </section>

            <!-- 趋势关键词 -->
            <section
              v-if="hasTrendKeywords(detailReport)"
              class="detail-section"
            >
              <h3 class="section-title">趋势关键词</h3>
              <div class="keyword-tags">
                <span
                  v-for="keyword in getTrendKeywords(detailReport)"
                  :key="keyword"
                  class="keyword-tag"
                >
                  {{ keyword }}
                </span>
              </div>
            </section>
          </div>

          <!-- Right Column -->
          <div class="column-right">
            <!-- 疏导建议 -->
            <section
              v-if="detailReport.advice"
              class="detail-section"
            >
              <h3 class="section-title">疏导建议</h3>
              <ul class="advice-list">
                <li
                  v-for="(text, i) in splitAdvice(detailReport.advice)"
                  :key="i"
                  class="advice-item"
                >
                  <span class="advice-dot" aria-hidden="true"></span>
                  <span class="advice-text">{{ text }}</span>
                </li>
              </ul>
            </section>
          </div>
        </div>
      </div>

      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { emotionApi } from '@/api/emotion'
import { ElMessage } from 'element-plus'
import EmotionTag from '@/components/EmotionTag.vue'

const reports = ref([])
const loading = ref(true)
const filterType = ref('')

const currentPage = ref(1)
const pageSize = ref(8)
const totalReports = ref(0)

const searchForm = ref({
  keyword: '',
  periodStart: '',
  periodEnd: '',
  createTime: ''
})

const detailVisible = ref(false)
const detailLoading = ref(false)
const detailReport = ref(null)

const dialogWidth = computed(() => {
  if (typeof window === 'undefined') return '800px'
  return window.innerWidth < 700 ? '92vw' : '800px'
})

const dialogAriaLabel = computed(() => {
  if (!detailReport.value) return '报告详情'
  return `${getTypeLabel(detailReport.value.type)} 报告详情`
})

// 获取 type 参数值
const getTypeParam = () => {
  return filterType.value || null
}

const handleSearch = () => {
  currentPage.value = 1
  fetchList()
}

const handleReset = () => {
  filterType.value = ''
  searchForm.value = {
    keyword: '',
    periodStart: '',
    periodEnd: '',
    createTime: ''
  }
  currentPage.value = 1
  fetchList()
}

watch(filterType, () => {
  currentPage.value = 1
  fetchList()
})

const fetchList = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    const typeParam = getTypeParam()
    if (typeParam !== null) {
      params.type = typeParam
    }
    if (searchForm.value.keyword) {
      params.keyword = searchForm.value.keyword
    }
    if (searchForm.value.periodStart) {
      params.periodStart = searchForm.value.periodStart
    }
    if (searchForm.value.periodEnd) {
      params.periodEnd = searchForm.value.periodEnd
    }
    if (searchForm.value.createTime) {
      params.createTime = searchForm.value.createTime
    }
    const res = await emotionApi.getReportList(params)
    const records = res.data?.records || res.data?.list || res.data?.content || []
    reports.value = records
    // Use returned total, or fallback to records length if total is 0
    const returnedTotal = res.total || res.data?.total || 0
    totalReports.value = returnedTotal > 0 ? returnedTotal : records.length
  } catch (e) {
    ElMessage.error('加载报告列表失败')
    reports.value = []
    totalReports.value = 0
  } finally {
    loading.value = false
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchList()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  currentPage.value = 1
  fetchList()
}

onMounted(fetchList)

const openDetail = async (report) => {
  detailVisible.value = true
  detailLoading.value = true
  detailReport.value = report
  try {
    const res = await emotionApi.getReportDetail(report.id)
    if (res?.data) {
      detailReport.value = res.data
    }
  } catch (e) {
    ElMessage.error('加载详情失败,已为你展示列表快照')
  } finally {
    detailLoading.value = false
  }
}

const getTypeLabel = (type) => {
  if (type === 1) return '周报'
  if (type === 2) return '月报'
  return '报告'
}

const formatPeriod = (report) => {
  if (!report) return ''
  const { periodStart, periodEnd } = report
  if (!periodStart || !periodEnd) return ''
  const fmt = (d) => {
    const date = typeof d === 'string' ? new Date(d) : d
    if (isNaN(date.getTime())) return ''
    const mm = String(date.getMonth() + 1).padStart(2, '0')
    const dd = String(date.getDate()).padStart(2, '0')
    return `${mm}/${dd}`
  }
  return `${fmt(periodStart)} – ${fmt(periodEnd)}`
}

const formatRelativeTime = (t) => {
  if (!t) return ''
  const date = typeof t === 'string' ? new Date(t) : t
  if (isNaN(date.getTime())) return ''
  const diffMs = Date.now() - date.getTime()
  const diffMin = Math.floor(diffMs / 60000)
  if (diffMin < 1) return '刚刚'
  if (diffMin < 60) return `${diffMin} 分钟前`
  const diffH = Math.floor(diffMin / 60)
  if (diffH < 24) return `${diffH} 小时前`
  const diffD = Math.floor(diffH / 24)
  if (diffD < 7) return `${diffD} 天前`
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  return `${date.getFullYear()}-${mm}-${dd}`
}

const getEmotionSummary = (report) => {
  if (!report) return {}

  // Try to find emotionSummary - check direct field first
  let summary = report.emotionSummary

  // If not found directly, check nested data object (common API wrapper pattern)
  if (!summary && report.data) {
    summary = report.data.emotionSummary
  }

  if (!summary) return {}

  // Already an object
  if (typeof summary === 'object') return summary

  // Parse JSON string (possibly doubly-escaped)
  if (typeof summary === 'string') {
    try {
      let parsed = JSON.parse(summary)
      // If result is still a string, parse again (doubly-escaped)
      if (typeof parsed === 'string') {
        parsed = JSON.parse(parsed)
      }
      return parsed
    } catch {
      return {}
    }
  }

  return {}
}

const getDominantEmotion = (report) => {
  const s = getEmotionSummary(report)
  return s.dominantEmotion || '平静'
}

const getRiskScore = (report) => {
  const s = getEmotionSummary(report)
  const score = s.maxRiskScore ?? s.avgRiskScore ?? 30
  return Math.max(0, Math.min(100, Number(score) || 0))
}

const getRiskLevel = (report) => {
  const score = getRiskScore(report)
  if (score >= 80) return 'CRISIS'
  if (score >= 60) return 'HIGH'
  if (score >= 40) return 'MEDIUM'
  return 'LOW'
}

const getRiskClass = (level) => {
  const map = {
    LOW: 'risk-low',
    MEDIUM: 'risk-medium',
    HIGH: 'risk-high',
    CRISIS: 'risk-crisis'
  }
  return map[level] || 'risk-low'
}

const getRiskDotClass = (report) => getRiskClass(getRiskLevel(report))

const getTrendSnippet = (report) => {
  const text = report?.trendAnalysis || ''
  if (!text) return '点击查看完整情绪分析'
  return text.length > 40 ? text.slice(0, 40) + '…' : text
}

const hasEmotionDistribution = (report) => {
  const s = getEmotionSummary(report)
  return !!(s.emotionDistribution && typeof s.emotionDistribution === 'object')
}

const getEmotionDistribution = (report) => {
  const s = getEmotionSummary(report)
  const dist = s.emotionDistribution || {}
  const entries = Object.entries(dist).filter(([, v]) => typeof v === 'number')
  if (entries.length === 0) return []
  const total = entries.reduce((sum, [, v]) => sum + v, 0) || 1
  return entries
    .map(([label, value]) => ({
      label,
      percent: Math.round((value / total) * 100)
    }))
    .sort((a, b) => b.percent - a.percent)
    .slice(0, 6)
}

const splitAdvice = (advice) => {
  if (!advice) return []
  return advice
    .split(/[;\n；。]/)
    .map((t) => t.trim())
    .filter(Boolean)
}

const getEmotionSummaryField = (report, field) => {
  const s = getEmotionSummary(report)
  return s[field] ?? '-'
}

const formatConfidence = (value) => {
  if (value === null || value === undefined || value === '-') return '-'
  return `${(Number(value) * 100).toFixed(0)}%`
}

const formatRiskLevel = (value) => {
  if (value === null || value === undefined || value === '-') return '-'
  const levelMap = { 0: '正常', 1: '关注', 2: '警告', 3: '危险' }
  return levelMap[value] ?? value
}

const hasAttentionPoints = (report) => {
  const s = getEmotionSummary(report)
  return !!(s.attentionPoints && Array.isArray(s.attentionPoints) && s.attentionPoints.length > 0)
}

const getAttentionPoints = (report) => {
  const s = getEmotionSummary(report)
  return s.attentionPoints || []
}

const hasTrendKeywords = (report) => {
  const s = getEmotionSummary(report)
  return !!(s.trendKeywords && Array.isArray(s.trendKeywords) && s.trendKeywords.length > 0)
}

const getTrendKeywords = (report) => {
  const s = getEmotionSummary(report)
  return s.trendKeywords || []
}
</script>

<style scoped>
.result-page {
  padding: var(--spacing-unit);
  max-width: 1200px;
  margin: 0 auto;
}

/* 页面头部 */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: var(--spacing-unit);
  flex-wrap: wrap;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.header-text {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: var(--font-size-h1);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: 0.5px;
}

.page-subtitle {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  margin: 0;
}

.generate-btn {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  padding: 10px 22px;
  border-radius: var(--radius-button);
  font-weight: 500;
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}

.generate-btn:hover {
  background-color: #5a8a69;
  border-color: #5a8a69;
  box-shadow: var(--shadow-hover);
}

/* 搜索栏 */
.search-bar {
  margin-bottom: var(--spacing-unit);
  background-color: var(--color-surface);
  padding: 16px;
  border-radius: var(--radius-card);
}

.search-conditions {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: nowrap;
  overflow-x: auto;
}

.search-conditions .el-select {
  width: 100px;
  flex-shrink: 0;
}

.keyword-input {
  width: 140px;
  flex-shrink: 0;
}

.date-picker {
  width: 130px;
  flex-shrink: 0;
}

.date-separator {
  color: var(--color-text-secondary);
  white-space: nowrap;
  flex-shrink: 0;
}

.search-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
}

.search-actions .el-button {
  min-width: 60px;
}

/* 骨架屏 */
.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-card {
  background-color: var(--color-surface);
  border-radius: var(--radius-card);
  padding: var(--spacing-unit);
  box-shadow: var(--shadow-card);
}

/* 卡片列表 */
.report-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

@media (prefers-reduced-motion: no-preference) {
  .report-card {
    animation: fade-in 280ms ease-out both;
  }
}

@keyframes fade-in {
  from {
    opacity: 0;
    transform: translateX(-6px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.report-card.horizontal {
  background-color: var(--color-surface);
  border-radius: var(--radius-card);
  padding: 16px 20px;
  box-shadow: var(--shadow-card);
  display: flex;
  align-items: center;
  gap: 16px;
  border: 1px solid transparent;
  transition: box-shadow 0.2s ease, border-color 0.2s ease;
}

.report-card.horizontal:hover {
  box-shadow: var(--shadow-hover);
  border-color: var(--color-border);
}

.risk-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.risk-dot.risk-low {
  background-color: var(--color-risk-low);
}
.risk-dot.risk-medium {
  background-color: var(--color-risk-medium);
}
.risk-dot.risk-high {
  background-color: var(--color-risk-high);
}
.risk-dot.risk-crisis {
  background-color: var(--color-risk-crisis);
}

.type-label {
  font-size: var(--font-size-label);
  background-color: rgba(107, 155, 122, 0.12);
  color: var(--color-primary);
  padding: 2px 8px;
  border-radius: var(--radius-tag);
  font-weight: 500;
  white-space: nowrap;
}

.period {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  font-variant-numeric: tabular-nums;
  white-space: nowrap;
}

.divider {
  color: var(--color-border);
  font-size: var(--font-size-small);
}

.dominant-emotion {
  font-size: var(--font-size-body);
  font-weight: 600;
  color: var(--color-text-primary);
  white-space: nowrap;
}

.trend-snippet {
  flex: 1;
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.create-time {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
  white-space: nowrap;
}

.detail-btn {
  background-color: transparent;
  border: 1px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--radius-button);
  padding: 6px 14px;
  font-size: var(--font-size-label);
  white-space: nowrap;
  transition: all 0.2s ease;
}

.detail-btn:hover {
  background-color: var(--color-primary);
  color: #fff;
}

/* 关注点 */
.attention-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.attention-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  line-height: 1.5;
}

.attention-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: var(--color-risk-medium);
  margin-top: 7px;
  flex-shrink: 0;
}

.attention-text {
  flex: 1;
}

/* 趋势关键词 */
.keyword-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.keyword-tag {
  font-size: var(--font-size-label);
  background-color: rgba(107, 155, 122, 0.12);
  color: var(--color-primary);
  padding: 4px 12px;
  border-radius: var(--radius-tag);
  font-weight: 500;
}

/* 分页 */
.pagination-wrap {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  padding-bottom: 24px;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px var(--spacing-unit);
  text-align: center;
}

.empty-icon {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-card);
  background: linear-gradient(135deg, rgba(107, 155, 122, 0.18), rgba(232, 168, 124, 0.18));
  margin-bottom: 24px;
}

.empty-state h2 {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.empty-state p {
  font-size: var(--font-size-body);
  color: var(--color-text-secondary);
  margin: 0 0 32px 0;
}

.empty-actions {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: center;
}

/* 弹窗 */
:deep(.report-dialog) {
  border-radius: var(--radius-card);
  overflow: hidden;
}

:deep(.report-dialog .el-dialog__header) {
  padding: 20px 24px 16px;
  border-bottom: 1px solid var(--color-border);
}

:deep(.report-dialog .el-dialog__body) {
  padding: 0;
  max-height: 75vh;
  overflow: hidden;
}

:deep(.report-dialog .el-dialog__footer) {
  padding: 12px 24px 20px;
  border-top: 1px solid var(--color-border);
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.dialog-type {
  font-size: var(--font-size-label);
  background-color: rgba(107, 155, 122, 0.12);
  color: var(--color-primary);
  padding: 3px 10px;
  border-radius: var(--radius-tag);
  font-weight: 500;
}

.dialog-period {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  font-variant-numeric: tabular-nums;
}

.dialog-skeleton {
  padding: 8px 0;
}

.dialog-body {
  padding: 0;
}

.dialog-columns {
  display: flex;
  gap: 20px;
  padding: 20px 24px;
  max-height: 70vh;
  overflow-y: auto;
}

.column-left {
  flex: 6;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.column-right {
  flex: 4;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-section {
  background-color: var(--color-background);
  border-radius: var(--radius-button);
  padding: 16px 18px;
}

.section-title {
  font-size: var(--font-size-small);
  font-weight: 600;
  color: var(--color-text-secondary);
  margin: 0 0 12px 0;
  letter-spacing: 0.5px;
}

.section-text {
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  line-height: 1.8;
  margin: 0;
  white-space: pre-wrap;
}

/* 情绪统计 */
.emotion-stats {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.stats-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.emotion-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-total {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.stats-row {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-label {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
}

.stat-value {
  font-size: var(--font-size-body);
  font-weight: 600;
  color: var(--color-text-primary);
}

.emotion-name {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-primary);
}

.risk-bar {
  height: 8px;
  background-color: var(--color-border);
  border-radius: 4px;
  overflow: hidden;
}

.risk-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.4s ease;
}

.risk-fill.risk-low {
  background-color: var(--color-risk-low);
}
.risk-fill.risk-medium {
  background-color: var(--color-risk-medium);
}
.risk-fill.risk-high {
  background-color: var(--color-risk-high);
}
.risk-fill.risk-crisis {
  background-color: var(--color-risk-crisis);
}

.risk-meta {
  font-size: var(--font-size-label);
  color: var(--color-text-secondary);
  margin: 0;
  font-variant-numeric: tabular-nums;
}

/* 情绪分布 */
.distribution-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.distribution-item {
  display: grid;
  grid-template-columns: 80px 1fr 44px;
  align-items: center;
  gap: 12px;
  font-size: var(--font-size-small);
  color: var(--color-text-primary);
}

.distribution-label {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.distribution-bar {
  height: 6px;
  background-color: var(--color-border);
  border-radius: 3px;
  overflow: hidden;
}

.distribution-fill {
  display: block;
  height: 100%;
  background-color: var(--color-primary);
  border-radius: 3px;
  transition: width 0.4s ease;
}

.distribution-value {
  text-align: right;
  font-variant-numeric: tabular-nums;
  color: var(--color-text-secondary);
}

/* 疏导建议 */
.advice-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.advice-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  line-height: 1.6;
}

.advice-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background-color: var(--color-primary);
  margin-top: 9px;
  flex-shrink: 0;
}

.advice-text {
  flex: 1;
}

/* 响应式 */
@media (max-width: 600px) {
  .report-card.horizontal {
    flex-wrap: wrap;
    gap: 10px;
    padding: 14px 16px;
  }
  .trend-snippet {
    order: 10;
    flex-basis: 100%;
  }
  .page-title {
    font-size: 24px;
  }
}
</style>