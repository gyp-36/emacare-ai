<template>
  <nav class="mobile-nav">
    <router-link
      v-for="item in navItems"
      :key="item.path"
      :to="item.path"
      class="mobile-nav-item"
      active-class="active"
    >
      <span class="nav-icon">{{ item.icon }}</span>
      <span class="nav-text">{{ item.label }}</span>
    </router-link>
  </nav>
</template>

<script setup>
const navItems = [
  { path: '/', icon: '📝', label: '输入' },
  { path: '/result', icon: '📊', label: '结果' },
  { path: '/history', icon: '📅', label: '历史' },
  { path: '/settings', icon: '👤', label: '设置' }
]
</script>

<style scoped>
.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: var(--color-surface);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 100;
}

@media (max-width: 767px) {
  .mobile-nav {
    display: flex;
  }
}

.mobile-nav-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: var(--color-text-secondary);
  text-decoration: none;
}

.mobile-nav-item.active {
  color: var(--color-primary);
}

.nav-icon {
  font-size: 20px;
}

.nav-text {
  font-size: 11px;
}
</style>