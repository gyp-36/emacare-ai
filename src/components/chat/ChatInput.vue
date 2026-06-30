<template>
  <div class="chat-input">
    <!-- 模式切换标签 -->
    <div class="mode-tabs">
      <button
        v-for="mode in modes"
        :key="mode.id"
        :class="['mode-tab', { active: currentMode === mode.id }]"
        :data-mode="mode.id"
        @click="setMode(mode.id)"
      >
        <component :is="mode.icon" />
        <span>{{ mode.label }}</span>
      </button>
    </div>

    <!-- 输入区域 -->
    <div class="input-container">
      <component
        :is="currentComponent"
        :sending="sending"
        @send="handleSend"
        @cancel="handleCancel"
        @analyze="handleAnalyze"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, h } from 'vue'
import { useConversationStore } from '@/stores/conversation'
import TextInput from './TextInput.vue'
import VoiceInput from './VoiceInput.vue'
import EmojiInput from './EmojiInput.vue'

const props = defineProps({
  sending: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['send', 'cancel', 'analyze'])

const conversationStore = useConversationStore()

// 模式定义
const modes = [
  {
    id: 'text',
    label: '文本',
    color: 'text',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z' }),
      h('polyline', { points: '14 2 14 8 20 8' }),
      h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
      h('line', { x1: 16, y1: 17, x2: 8, y2: 17 })
    ])
  },
  {
    id: 'voice',
    label: '语音',
    color: 'voice',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z' }),
      h('path', { d: 'M19 10v2a7 7 0 0 1-14 0v-2' }),
      h('line', { x1: 12, y1: 19, x2: 12, y2: 23 }),
      h('line', { x1: 8, y1: 23, x2: 16, y2: 23 })
    ])
  },
  {
    id: 'expression',
    label: '表情',
    color: 'expression',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('circle', { cx: 12, cy: 12, r: 10 }),
      h('path', { d: 'M8 14s1.5 2 4 2 4-2 4-2' }),
      h('line', { x1: 9, y1: 9, x2: 9.01, y2: 9 }),
      h('line', { x1: 15, y1: 9, x2: 15.01, y2: 9 })
    ])
  }
]

const currentMode = computed(() => conversationStore.inputMode)

const currentComponent = computed(() => {
  switch (currentMode.value) {
    case 'voice':
      return VoiceInput
    case 'expression':
      return EmojiInput
    default:
      return TextInput
  }
})

const setMode = (mode) => {
  conversationStore.setInputMode(mode)
}

const handleSend = (data) => {
  emit('send', data)
}

const handleCancel = (error) => {
  emit('cancel', error)
}

const handleAnalyze = (result) => {
  emit('analyze', result)
}
</script>

<style scoped>
.chat-input {
  background-color: var(--color-surface);
  border-top: 1px solid var(--color-border);
  padding: var(--spacing-unit);
}

.mode-tabs {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
}

.mode-tab {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: transparent;
  border: 2px solid var(--color-border);
  border-radius: 24px;
  color: var(--color-text-secondary);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.mode-tab:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.mode-tab.active {
  background-color: var(--color-primary);
  border-color: var(--color-primary);
  color: white;
}

.mode-tab.active[data-mode="voice"] {
  background-color: var(--color-accent);
  border-color: var(--color-accent);
}

.mode-tab.active[data-mode="expression"] {
  background-color: var(--color-text-secondary);
  border-color: var(--color-text-secondary);
}

.input-container {
  min-height: 100px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .mode-tabs {
    gap: 12px;
  }

  .mode-tab span {
    display: none;
  }

  .mode-tab {
    padding: 12px;
    border-radius: 50%;
    width: 44px;
    height: 44px;
    justify-content: center;
  }
}
</style>
