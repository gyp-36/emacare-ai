<template>
  <div class="main-layout">
    <Sidebar />
    <div class="main-content">
      <main class="page-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
</script>

<style scoped>
.main-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background-color: var(--color-background);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.page-content {
  flex: 1;
  display: flex;
  min-height: 0;
}

/* 移动端 */
@media (max-width: 767px) {
  .main-content {
    padding-bottom: 60px;
  }
}
</style>
