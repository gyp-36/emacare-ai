<template>
  <span class="emotion-tag" :class="tagClass">
    {{ tagText }}
  </span>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  level: {
    type: String,
    default: 'LOW',
    validator: (value) => ['LOW', 'MEDIUM', 'HIGH', 'CRISIS'].includes(value)
  }
})

const tagClass = computed(() => {
  return `tag-${props.level.toLowerCase()}`
})

const tagText = computed(() => {
  const map = {
    'LOW': '低风险',
    'MEDIUM': '中风险',
    'HIGH': '高风险',
    'CRISIS': '危机'
  }
  return map[props.level] || '低风险'
})
</script>

<style scoped>
.emotion-tag {
  display: inline-flex;
  align-items: center;
  padding: 4px 12px;
  border-radius: var(--radius-tag);
  font-size: var(--font-size-small);
  font-weight: 500;
}

.tag-low {
  background-color: rgba(107, 155, 122, 0.12);
  color: var(--color-risk-low);
}

.tag-medium {
  background-color: rgba(232, 196, 104, 0.15);
  color: #B8860B;
}

.tag-high {
  background-color: rgba(232, 168, 124, 0.15);
  color: #C27040;
}

.tag-crisis {
  background-color: rgba(229, 115, 115, 0.15);
  color: var(--color-risk-crisis);
}
</style>