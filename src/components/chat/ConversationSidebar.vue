<template>
  <div class="conversation-sidebar">
    <!-- 顶部区域: 搜索 + 新建 -->
    <div class="sidebar-header">
      <!-- 搜索框 -->
      <el-input
        v-model="searchInput"
        placeholder="搜索会话..."
        clearable
        @input="handleSearch"
        class="search-input"
      >
        <template #prefix>
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8" />
            <line x1="21" y1="21" x2="16.65" y2="16.65" />
          </svg>
        </template>
      </el-input>

      <!-- 新建对话按钮 -->
      <el-button type="primary" @click="handleNewChat" class="new-chat-btn">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="btn-icon">
          <line x1="12" y1="5" x2="12" y2="19" />
          <line x1="5" y1="12" x2="19" y2="12" />
        </svg>
        新建会话
      </el-button>
    </div>

    <!-- 对话列表 (可滚动) -->
    <div class="conversation-list">
      <div
        v-for="conv in conversationStore.filteredConversations"
        :key="conv.id"
        class="conversation-item"
        :class="{ active: conv.id === conversationStore.currentConversation?.id }"
        @click="handleSelect(conv.id)"
      >
        <div class="conv-icon">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
          </svg>
        </div>
        <div class="conv-info">
          <div class="conv-title">{{ conv.title }}</div>
          <div class="conv-preview">{{ conv.title }}</div>
        </div>
        <div class="conv-actions">
          <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, conv)">
            <el-button text class="action-btn">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                <circle cx="12" cy="6" r="2" />
                <circle cx="12" cy="12" r="2" />
                <circle cx="12" cy="18" r="2" />
              </svg>
            </el-button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="rename">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="dropdown-icon">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7" />
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z" />
                  </svg>
                  修改标题
                </el-dropdown-item>
                <el-dropdown-item command="delete" divided>
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" class="dropdown-icon">
                    <polyline points="3 6 5 6 21 6" />
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2" />
                  </svg>
                  删除对话
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="conversationStore.filteredConversations.length === 0" class="empty-state">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="empty-icon">
          <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
        </svg>
        <p v-if="searchInput">未找到匹配的会话</p>
        <p v-else>暂无会话记录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useConversationStore } from '@/stores/conversation'
import { ElMessageBox, ElMessage } from 'element-plus'

const conversationStore = useConversationStore()
const searchInput = ref('')

// 搜索处理
const handleSearch = (val) => {
  conversationStore.setSearchQuery(val)
}

// 选择对话
const handleSelect = (id) => {
  conversationStore.selectConversation(id)
}

// 新建对话
const handleNewChat = () => {
  conversationStore.createConversation()
}

// 处理下拉菜单命令
const handleCommand = async (command, conv) => {
  if (command === 'rename') {
    try {
      const { value } = await ElMessageBox.prompt('请输入新的会话标题', '修改标题', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: conv.title,
        inputPattern: /\S+/,
        inputErrorMessage: '标题不能为空'
      })
      await conversationStore.updateConversationTitle(conv.id, value)
      ElMessage.success('标题已更新')
    } catch {
      // 用户取消
    }
  } else if (command === 'delete') {
    try {
      await ElMessageBox.confirm('确定要删除这个会话吗？删除后无法恢复。', '删除会话', {
        confirmButtonText: '删除',
        cancelButtonText: '取消',
        type: 'warning'
      })
      await conversationStore.deleteConversation(conv.id)
      ElMessage.success('会话已删除')
    } catch {
      // 用户取消
    }
  }
}

// 初始化加载对话列表
conversationStore.fetchConversationList()
</script>

<style scoped>
.conversation-sidebar {
  width: 280px;
  height: 100%;
  background-color: var(--color-surface);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sidebar-header {
  flex-shrink: 0;
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  border-bottom: 1px solid var(--color-border);
}

.new-chat-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.btn-icon {
  stroke-width: 2.5;
}

.search-input {
  width: 100%;
}

.conversation-list {
  flex: 1;
  overflow-y: scroll;
  padding: 8px;
  scrollbar-width: thin;
  scrollbar-color: #6B9B7A rgba(107, 155, 122, 0.12);
}

.conversation-item {
  display: flex;
  align-items: center;
  padding: 12px;
  border-radius: var(--radius-card);
  cursor: pointer;
  transition: background-color 0.15s ease;
  margin-bottom: 4px;
}

.conversation-item:hover {
  background-color: rgba(107, 155, 122, 0.08);
}

.conversation-item.active {
  background-color: rgba(107, 155, 122, 0.12);
}

.conv-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background-color: rgba(107, 155, 122, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-primary);
  flex-shrink: 0;
}

.conv-info {
  flex: 1;
  min-width: 0;
  margin-left: 12px;
}

.conv-title {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  word-break: break-word;
  white-space: pre-wrap;
}

.conv-preview {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
  word-break: break-word;
  white-space: pre-wrap;
}

.conv-actions {
  opacity: 0;
  transition: opacity 0.15s ease;
}

.conversation-item:hover .conv-actions {
  opacity: 1;
}

.action-btn {
  padding: 4px;
  color: var(--color-text-secondary);
}

.action-btn:hover {
  color: var(--color-text-primary);
}

.dropdown-icon {
  margin-right: 8px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--color-text-secondary);
}

.empty-icon {
  opacity: 0.5;
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 14px;
  text-align: center;
}

/* 滚动条样式 */
.conversation-list::-webkit-scrollbar {
  width: 10px;
}

.conversation-list::-webkit-scrollbar-track {
  background: rgba(107, 155, 122, 0.12);
  border-radius: 5px;
}

.conversation-list::-webkit-scrollbar-thumb {
  background-color: #6B9B7A;
  border-radius: 5px;
  min-height: 40px;
}

.conversation-list::-webkit-scrollbar-thumb:hover {
  background-color: #5A8A68;
}
</style>
