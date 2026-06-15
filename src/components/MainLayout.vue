<template>
  <div class="main-layout">
    <Sidebar />
    <div class="main-content">
      <Header />
      <main class="page-content">
        <div class="content-wrapper">
          <router-view />
        </div>
      </main>
    </div>
    <SidebarMobile />
  </div>
</template>

<script setup>
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import SidebarMobile from './SidebarMobile.vue'
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  background-color: var(--color-background);
}

.main-content {
  margin-left: var(--sidebar-width);
  padding-top: var(--header-height);
  min-height: 100vh;
}

.page-content {
  padding-bottom: 60px;
}

.content-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: var(--spacing-page);
}

@media (max-width: 767px) {
  .content-wrapper {
    padding: 16px;
  }
}
</style>