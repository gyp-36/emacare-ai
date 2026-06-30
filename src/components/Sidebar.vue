<template>
  <aside class="sidebar">
    <!-- Logo 区域 -->
    <div class="sidebar-logo">
      <span class="logo-icon">🌿</span>
      <span class="logo-text">EmoCare</span>
    </div>

    <!-- 导航菜单 -->
    <nav class="sidebar-nav">
      <router-link
        v-for="item in menuItems"
        :key="item.path"
        :to="item.path"
        class="nav-item"
        :class="{ active: isActive(item.path) }"
      >
        <span class="nav-icon">{{ item.icon }}</span>
        <span class="nav-text">{{ item.label }}</span>
      </router-link>
    </nav>

    <!-- 底部用户信息 -->
    <div class="sidebar-footer">
      <div class="user-info">
        <div class="user-avatar">👤</div>
        <div class="user-details">
          <span class="user-name">{{ username }}</span>
          <span class="user-status">在线</span>
        </div>
      </div>
      <button class="logout-btn" @click="handleLogout">
        退出登录
      </button>
    </div>
  </aside>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const username = computed(() => userStore.username || '用户')

const menuItems = [
  { path: '/', label: '情绪输入', icon: '💬' },
  { path: '/result', label: '分析结果', icon: '📊' },
  { path: '/history', label: '历史记录', icon: '📜' },
  { path: '/settings', label: '个人设置', icon: '⚙️' }
]

const isActive = (path) => {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}

const handleLogout = async () => {
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  background-color: var(--color-sidebar);
  display: flex;
  flex-direction: column;
  border-right: 1px solid var(--color-border);
  flex-shrink: 0;
  position: sticky;
  top: 0;
}

/* Logo 区域 */
.sidebar-logo {
  display: flex;
  align-items: center;
  gap: var(--spacing-unit);
  padding: 24px var(--spacing-unit);
  border-bottom: 1px solid var(--color-border);
}

.logo-icon {
  font-size: 28px;
}

.logo-text {
  font-size: var(--font-size-h2);
  font-weight: 600;
  color: var(--color-primary);
}

/* 导航菜单 */
.sidebar-nav {
  flex: 1;
  padding: var(--spacing-unit) 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: var(--radius-button);
  text-decoration: none;
  color: var(--color-text-secondary);
  font-size: var(--font-size-body);
  transition: all 0.2s ease;
}

.nav-item:hover {
  background-color: rgba(107, 155, 122, 0.08);
  color: var(--color-primary);
}

.nav-item.active {
  background-color: var(--color-primary);
  color: white;
}

.nav-icon {
  font-size: 20px;
}

/* 底部用户信息 */
.sidebar-footer {
  padding: var(--spacing-unit);
  border-top: 1px solid var(--color-border);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  background-color: var(--color-secondary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.user-details {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: var(--font-size-body);
  font-weight: 500;
  color: var(--color-text-primary);
}

.user-status {
  font-size: var(--font-size-small);
  color: var(--color-risk-low);
}

.logout-btn {
  width: 100%;
  padding: 10px 16px;
  background-color: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-button);
  color: var(--color-text-secondary);
  font-size: var(--font-size-small);
  cursor: pointer;
  transition: all 0.2s ease;
}

.logout-btn:hover {
  background-color: var(--color-accent);
  border-color: var(--color-accent);
  color: white;
}

/* 平板端侧边栏 */
@media (max-width: 1199px) {
  .sidebar .logo-text,
  .sidebar .nav-text,
  .sidebar .user-name {
    display: none;
  }
}

/* 移动端隐藏侧边栏 */
@media (max-width: 767px) {
  .sidebar {
    display: none;
  }
}
</style>
