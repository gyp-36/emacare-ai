<template>
  <div class="chat-panel">
    <div class="chat-messages-container">
      <ChatMessages />
    </div>
    <div class="chat-input-container">
      <ChatInput :sending="sending" @send="$emit('send', $event)" @cancel="$emit('cancel', $event)" />
    </div>
  </div>
</template>

<script setup>
import ChatMessages from './ChatMessages.vue'
import ChatInput from './ChatInput.vue'

defineProps({
  sending: {
    type: Boolean,
    default: false
  }
})

defineEmits(['send', 'cancel'])
</script>

<style scoped>
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;
}

.chat-messages-container {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-input-container {
  flex-shrink: 0;
}
</style>
