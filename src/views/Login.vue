<template>
  <div class="login-page">
    <div class="login-card">
      <h1>EmoCare AI 🌿</h1>
      <p>情绪健康助手</p>
      <div class="login-placeholder">
        <p>登录功能开发中...</p>
        <el-button type="primary" @click="handleDemoLogin">
          演示登录
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const handleDemoLogin = () => {
  localStorage.setItem('token', 'demo-token')
  router.push('/')
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-primary) 0%, #8FB89E 100%);
}

.login-card {
  background: var(--color-surface);
  padding: 48px;
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-hover);
  text-align: center;
  min-width: 360px;
}

.login-card h1 {
  font-size: 28px;
  margin-bottom: 8px;
  color: var(--color-primary);
}

.login-card p {
  color: var(--color-text-secondary);
  margin-bottom: 32px;
}

.login-placeholder {
  padding: 24px;
  background: var(--color-sidebar);
  border-radius: var(--radius-button);
}

.login-placeholder p {
  margin-bottom: 16px;
  font-size: var(--font-size-small);
}
</style>
