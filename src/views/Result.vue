<template>
  <div class="result-page">
    <div v-if="result" class="result-container">
      <!-- 分析结果卡片 -->
      <div class="result-card">
        <div class="result-header">
          <span class="result-icon">💬</span>
          <h2>小E的分析</h2>
        </div>

        <div class="result-content">
          <p class="result-text">
            从你的描述中，我感受到了<span class="emotion-tag">{{ result.fusedEmotion || '平静' }}</span>的情绪...
          </p>

          <div class="result-stats">
            <div class="stat-item">
              <span class="stat-label">情绪类型</span>
              <span class="stat-value">{{ result.fusedEmotion || '平静' }}</span>
            </div>
            <div class="stat-item">
              <span class="stat-label">置信度</span>
              <span class="stat-value">{{ ((result.confidence || 0.8) * 100).toFixed(0) }}%</span>
            </div>
          </div>

          <div class="risk-indicator">
            <span class="risk-label">风险等级</span>
            <div class="risk-bar">
              <div
                class="risk-fill"
                :class="getRiskClass(result.riskLevel)"
                :style="{ width: (result.riskScore || 30) + '%' }"
              ></div>
            </div>
            <EmotionTag :level="result.riskLevel || 'LOW'" />
          </div>

          <p class="result-note">
            不用担心，这很常见<br>
            让我们一起来看看怎么缓解...
          </p>
        </div>
      </div>

      <!-- 疏导建议卡片 -->
      <div class="advice-card">
        <div class="advice-header">
          <span class="advice-icon">💚</span>
          <h2>疏导建议</h2>
        </div>

        <div class="advice-list">
          <div v-for="(advice, index) in adviceList" :key="index" class="advice-item">
            <span class="advice-icon">{{ advice.icon }}</span>
            <div class="advice-content">
              <h3>{{ advice.title }}</h3>
              <p>{{ advice.desc }}</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button type="primary" @click="$router.push('/')">
          💬 继续对话
        </el-button>
        <el-button @click="handleCopy">
          📋 复制内容
        </el-button>
        <el-button @click="handleFeedback(true)">
          ✅ 有帮助
        </el-button>
        <el-button @click="handleFeedback(false)">
          ❌ 意义不大
        </el-button>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <div class="empty-icon">🌿</div>
      <h2>暂无分析结果</h2>
      <p>先进行一次情绪记录吧</p>
      <el-button type="primary" @click="$router.push('/')">
        去记录
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useEmotionStore } from '@/stores/emotion'
import { ElMessage } from 'element-plus'
import EmotionTag from '@/components/EmotionTag.vue'

const emotionStore = useEmotionStore()
const result = computed(() => emotionStore.currentResult)

// 默认建议
const getDefaultAdvice = () => [
  { icon: '🌬️', title: '深呼吸练习', desc: '吸气4秒，屏息4秒，呼气4秒，重复3次' },
  { icon: '📝', title: '情绪日记', desc: '记录今天让你感到压力的事情' },
  { icon: '🏃', title: '适度运动', desc: '散步15分钟或做些简单的伸展' },
  { icon: '🎵', title: '听音乐放松', desc: '选择舒缓轻柔的音乐' }
]

// 动态获取疏导建议
const adviceList = computed(() => {
  if (!result.value) return getDefaultAdvice()
  return result.value.adviceList || result.value.comfortContent || getDefaultAdvice()
})

const getRiskClass = (level) => {
  const map = {
    'LOW': 'risk-low',
    'MEDIUM': 'risk-medium',
    'HIGH': 'risk-high',
    'CRISIS': 'risk-crisis'
  }
  return map[level] || 'risk-low'
}

const handleCopy = async () => {
  if (!result.value) return
  const content = `
情绪类型：${result.value.fusedEmotion}
风险等级：${result.value.riskLevel}
置信度：${((result.value.confidence || 0.8) * 100).toFixed(0)}%
${result.value.comfortText || ''}
  `.trim()
  await navigator.clipboard.writeText(content)
  ElMessage.success('已复制到剪贴板')
}

const handleFeedback = async (helpful = true) => {
  if (!result.value) return
  // TODO: 调用反馈API（如果有）
  ElMessage.success(helpful ? '感谢您的反馈' : '已记录您的反馈')
}
</script>

<style scoped>
.result-page {
  padding: var(--spacing-unit);
  max-width: 800px;
  margin: 0 auto;
}

.result-container {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-unit);
}

/* 结果卡片 */
.result-card {
  background-color: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-unit);
}

.result-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: var(--spacing-unit);
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border);
}

.result-icon {
  font-size: 32px;
}

.result-header h2 {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.result-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.result-text {
  font-size: var(--font-size-body);
  color: var(--color-text-primary);
  line-height: 1.8;
}

.result-text .emotion-tag {
  background-color: rgba(107, 155, 122, 0.12);
  color: var(--color-primary);
  padding: 2px 8px;
  border-radius: var(--radius-tag);
  font-weight: 500;
}

.result-stats {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 16px;
  background-color: var(--color-background);
  border-radius: var(--radius-button);
}

.stat-label {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
}

.stat-value {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-primary);
}

/* 风险指示器 */
.risk-indicator {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.risk-label {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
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
  transition: width 0.3s ease;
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

.result-note {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  text-align: center;
  padding: 16px;
  background-color: rgba(107, 155, 122, 0.06);
  border-radius: var(--radius-button);
  line-height: 1.6;
}

/* 建议卡片 */
.advice-card {
  background-color: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-unit);
}

.advice-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: var(--spacing-unit);
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border);
}

.advice-icon {
  font-size: 32px;
}

.advice-header h2 {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.advice-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.advice-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 16px;
  background-color: var(--color-background);
  border-radius: var(--radius-button);
  transition: all 0.2s ease;
}

.advice-item:hover {
  background-color: rgba(107, 155, 122, 0.08);
  transform: translateX(4px);
}

.advice-item .advice-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.advice-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.advice-content h3 {
  font-size: var(--font-size-body);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.advice-content p {
  font-size: var(--font-size-small);
  color: var(--color-text-secondary);
  margin: 0;
  line-height: 1.5;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: var(--spacing-unit) 0;
}

.action-buttons .el-button {
  padding: 12px 24px;
  border-radius: var(--radius-button);
  font-weight: 500;
}

.action-buttons .el-button--primary {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
}

.action-buttons .el-button--primary:hover {
  background-color: #5a8a69;
  border-color: #5a8a69;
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
  font-size: 80px;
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

.empty-state .el-button--primary {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  padding: 12px 32px;
  border-radius: var(--radius-button);
}

.empty-state .el-button--primary:hover {
  background-color: #5a8a69;
  border-color: #5a8a69;
}
</style>