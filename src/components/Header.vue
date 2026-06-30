<template>
  <header class="header">
    <div class="header-left">
      <h1 class="welcome-text">{{ welcomeMessage }}</h1>
    </div>

    <div class="header-right">
      <el-dropdown @command="handleCommand" trigger="click">
        <div class="user-menu">
          <div class="user-avatar">👤</div>
          <span class="user-name">{{ username }}</span>
          <span class="dropdown-arrow">▼</span>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="settings">
              <span class="menu-icon">⚙️</span>
              个人设置
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <span class="menu-icon">🚪</span>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElDropdown, ElDropdownMenu, ElDropdownItem } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const username = computed(() => userStore.username || '用户')

const welcomeMessage = computed(() => {
  const hour = new Date().getHours()
  if (hour < 12) {
    return '早上好'
  } else if (hour < 18) {
    return '下午好'
  } else {
    return '晚上好'
  }
})

const handleCommand = (command) => {
  switch (command) {
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = async () => {
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.header {
  height: var(--header-height);
  background-color: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-page);
  position: fixed;
  top: 0;
  left: var(--sidebar-width);
  right: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
}

.welcome-text {
  font-size: var(--font-size-h2);
  font-weight: 500;
  color: var(--color-text-primary);
}

.header-right {
  display: flex;
  align-items: center;
}

.user-menu {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: var(--radius-button);
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.user-menu:hover {
  background-color: rgba(107, 155, 122, 0.08);
}

.user-avatar {
  width: 36px;
  height: 36px;
  background-color: var(--color-secondary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.user-name {
  font-size: var(--font-size-body);
  font-weight: 500;
  color: var(--color-text-primary);
}

.dropdown-arrow {
  font-size: 10px;
  color: var(--color-text-secondary);
}

.menu-icon {
  margin-right: 8px;
}
</style>

<style>
/* Element Plus 下拉菜单样式覆盖 */
.el-dropdown-menu {
  padding: 8px 0;
}

.el-dropdown-menu__item {
  padding: 10px 20px;
  font-size: var(--font-size-body);
  display: flex;
  align-items: center;
}

.el-dropdown-menu__item--divided {
  margin-top: 8px;
  border-top: 1px solid var(--color-border);
}
</style>
