<template>
  <div class="login-page">
    <!-- 暖系心理疗愈背景 -->
    <div class="warm-healing-bg">
      <!-- 柔和暖色天空渐变 -->
      <div class="warm-sky"></div>

      <!-- 动态彩色泡泡 -->
      <div class="bubbles-container">
        <div class="bubble bubble-1"></div>
        <div class="bubble bubble-2"></div>
        <div class="bubble bubble-3"></div>
        <div class="bubble bubble-4"></div>
        <div class="bubble bubble-5"></div>
        <div class="bubble bubble-6"></div>
        <div class="bubble bubble-7"></div>
        <div class="bubble bubble-8"></div>
        <div class="bubble bubble-9"></div>
        <div class="bubble bubble-10"></div>
        <div class="bubble bubble-11"></div>
        <div class="bubble bubble-12"></div>
        <div class="bubble bubble-13"></div>
        <div class="bubble bubble-14"></div>
        <div class="bubble bubble-15"></div>
        <div class="bubble bubble-16"></div>
        <div class="bubble bubble-17"></div>
        <div class="bubble bubble-18"></div>
        <div class="bubble bubble-19"></div>
        <div class="bubble bubble-20"></div>
      </div>

      <!-- 飘舞的蝴蝶 -->
      <div class="butterflies-container">
        <!-- 蝴蝶1 - 珊瑚色 -->
        <svg class="butterfly butterfly-1" viewBox="0 0 60 50" xmlns="http://www.w3.org/2000/svg">
          <g class="wing-left">
            <ellipse cx="18" cy="20" rx="16" ry="18" fill="url(#coralGrad)" opacity="0.9"/>
            <ellipse cx="16" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <g class="wing-right">
            <ellipse cx="42" cy="20" rx="16" ry="18" fill="url(#coralGrad)" opacity="0.9"/>
            <ellipse cx="44" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <ellipse cx="30" cy="30" rx="3" ry="15" fill="#5D4E37"/>
          <line x1="28" y1="18" x2="22" y2="12" stroke="#5D4E37" stroke-width="1.5"/>
          <line x1="32" y1="18" x2="38" y2="12" stroke="#5D4E37" stroke-width="1.5"/>
          <circle cx="22" cy="12" r="1.5" fill="#5D4E37"/>
          <circle cx="38" cy="12" r="1.5" fill="#5D4E37"/>
          <defs>
            <linearGradient id="coralGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#FFB5A7"/>
              <stop offset="50%" stop-color="#F8A085"/>
              <stop offset="100%" stop-color="#E88B73"/>
            </linearGradient>
          </defs>
        </svg>

        <!-- 蝴蝶2 - 暖黄色 -->
        <svg class="butterfly butterfly-2" viewBox="0 0 60 50" xmlns="http://www.w3.org/2000/svg">
          <g class="wing-left">
            <ellipse cx="18" cy="20" rx="16" ry="18" fill="url(#yellowGrad)" opacity="0.9"/>
            <ellipse cx="16" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <g class="wing-right">
            <ellipse cx="42" cy="20" rx="16" ry="18" fill="url(#yellowGrad)" opacity="0.9"/>
            <ellipse cx="44" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <ellipse cx="30" cy="30" rx="3" ry="15" fill="#8B7355"/>
          <line x1="28" y1="18" x2="22" y2="12" stroke="#8B7355" stroke-width="1.5"/>
          <line x1="32" y1="18" x2="38" y2="12" stroke="#8B7355" stroke-width="1.5"/>
          <circle cx="22" cy="12" r="1.5" fill="#8B7355"/>
          <circle cx="38" cy="12" r="1.5" fill="#8B7355"/>
          <defs>
            <linearGradient id="yellowGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#FFE5A0"/>
              <stop offset="50%" stop-color="#FFD97D"/>
              <stop offset="100%" stop-color="#F5C56B"/>
            </linearGradient>
          </defs>
        </svg>

        <!-- 蝴蝶3 - 粉紫色 -->
        <svg class="butterfly butterfly-3" viewBox="0 0 60 50" xmlns="http://www.w3.org/2000/svg">
          <g class="wing-left">
            <ellipse cx="18" cy="20" rx="16" ry="18" fill="url(#pinkGrad)" opacity="0.9"/>
            <ellipse cx="16" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <g class="wing-right">
            <ellipse cx="42" cy="20" rx="16" ry="18" fill="url(#pinkGrad)" opacity="0.9"/>
            <ellipse cx="44" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <ellipse cx="30" cy="30" rx="3" ry="15" fill="#6B5B7A"/>
          <line x1="28" y1="18" x2="22" y2="12" stroke="#6B5B7A" stroke-width="1.5"/>
          <line x1="32" y1="18" x2="38" y2="12" stroke="#6B5B7A" stroke-width="1.5"/>
          <circle cx="22" cy="12" r="1.5" fill="#6B5B7A"/>
          <circle cx="38" cy="12" r="1.5" fill="#6B5B7A"/>
          <defs>
            <linearGradient id="pinkGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#F0C2D0"/>
              <stop offset="50%" stop-color="#E5A8C0"/>
              <stop offset="100%" stop-color="#D98BA8"/>
            </linearGradient>
          </defs>
        </svg>

        <!-- 蝴蝶4 - 薄荷绿 -->
        <svg class="butterfly butterfly-4" viewBox="0 0 60 50" xmlns="http://www.w3.org/2000/svg">
          <g class="wing-left">
            <ellipse cx="18" cy="20" rx="16" ry="18" fill="url(#mintGrad)" opacity="0.9"/>
            <ellipse cx="16" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <g class="wing-right">
            <ellipse cx="42" cy="20" rx="16" ry="18" fill="url(#mintGrad)" opacity="0.9"/>
            <ellipse cx="44" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.3)"/>
          </g>
          <ellipse cx="30" cy="30" rx="3" ry="15" fill="#4A6B5A"/>
          <line x1="28" y1="18" x2="22" y2="12" stroke="#4A6B5A" stroke-width="1.5"/>
          <line x1="32" y1="18" x2="38" y2="12" stroke="#4A6B5A" stroke-width="1.5"/>
          <circle cx="22" cy="12" r="1.5" fill="#4A6B5A"/>
          <circle cx="38" cy="12" r="1.5" fill="#4A6B5A"/>
          <defs>
            <linearGradient id="mintGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#B8E8D4"/>
              <stop offset="50%" stop-color="#98D4BE"/>
              <stop offset="100%" stop-color="#7AC0A8"/>
            </linearGradient>
          </defs>
        </svg>

        <!-- 蝴蝶5 - 天蓝色 -->
        <svg class="butterfly butterfly-5" viewBox="0 0 60 50" xmlns="http://www.w3.org/2000/svg">
          <g class="wing-left">
            <ellipse cx="18" cy="20" rx="16" ry="18" fill="url(#skyGrad)" opacity="0.9"/>
            <ellipse cx="16" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.4)"/>
          </g>
          <g class="wing-right">
            <ellipse cx="42" cy="20" rx="16" ry="18" fill="url(#skyGrad)" opacity="0.9"/>
            <ellipse cx="44" cy="25" rx="8" ry="10" fill="rgba(255,255,255,0.4)"/>
          </g>
          <ellipse cx="30" cy="30" rx="3" ry="15" fill="#5A6B7A"/>
          <line x1="28" y1="18" x2="22" y2="12" stroke="#5A6B7A" stroke-width="1.5"/>
          <line x1="32" y1="18" x2="38" y2="12" stroke="#5A6B7A" stroke-width="1.5"/>
          <circle cx="22" cy="12" r="1.5" fill="#5A6B7A"/>
          <circle cx="38" cy="12" r="1.5" fill="#5A6B7A"/>
          <defs>
            <linearGradient id="skyGrad" x1="0%" y1="0%" x2="100%" y2="100%">
              <stop offset="0%" stop-color="#A8D8EA"/>
              <stop offset="50%" stop-color="#88C8E0"/>
              <stop offset="100%" stop-color="#68B8D8"/>
            </linearGradient>
          </defs>
        </svg>
      </div>

      <!-- 治愈光点 - 暖色 -->
      <div class="warm-orb orb-1"></div>
      <div class="warm-orb orb-2"></div>
      <div class="warm-orb orb-3"></div>
      <div class="warm-orb orb-4"></div>
      <div class="warm-orb orb-5"></div>

      <!-- 轻柔的彩色花瓣漂浮 -->
      <div class="floating-petal petal-1"></div>
      <div class="floating-petal petal-2"></div>
      <div class="floating-petal petal-3"></div>
      <div class="floating-petal petal-4"></div>
      <div class="floating-petal petal-5"></div>
      <div class="floating-petal petal-6"></div>

      <!-- 前景暖色植物装饰 -->
      <svg class="warm-foreground-plants" viewBox="0 0 1440 80" preserveAspectRatio="none">
        <!-- 左侧暖色花朵 -->
        <g class="warm-flower flower-1">
          <line x1="60" y1="80" x2="60" y2="35" stroke="#A88B6B" stroke-width="3"/>
          <circle cx="60" cy="28" r="12" fill="#F8C4A8"/>
          <circle cx="60" cy="28" r="6" fill="#FFE5A0"/>
        </g>
        <g class="warm-flower flower-2">
          <line x1="95" y1="80" x2="92" y2="45" stroke="#A88B6B" stroke-width="2.5"/>
          <circle cx="92" cy="38" r="9" fill="#FFB5A7"/>
          <circle cx="92" cy="38" r="4.5" fill="#FFE5A0"/>
        </g>
        <!-- 右侧暖色花朵 -->
        <g class="warm-flower flower-3">
          <line x1="1350" y1="80" x2="1355" y2="40" stroke="#A88B6B" stroke-width="3"/>
          <circle cx="1355" cy="33" r="11" fill="#E5A8C0"/>
          <circle cx="1355" cy="33" r="5.5" fill="#FFE5A0"/>
        </g>
        <g class="warm-flower flower-4">
          <line x1="1385" y1="80" x2="1388" y2="50" stroke="#A88B6B" stroke-width="2.5"/>
          <circle cx="1388" cy="43" r="8" fill="#B8E8D4"/>
          <circle cx="1388" cy="43" r="4" fill="#FFE5A0"/>
        </g>
        <!-- 底部暖色草叶 -->
        <path class="warm-leaf leaf-1" d="M30 80 Q35 60 25 40" stroke="#C49A7A" stroke-width="2" fill="none"/>
        <path class="warm-leaf leaf-2" d="M45 80 Q50 55 42 35" stroke="#D4A88C" stroke-width="2" fill="none"/>
        <path class="warm-leaf leaf-3" d="M1400 80 Q1395 55 1405 35" stroke="#C49A7A" stroke-width="2" fill="none"/>
        <path class="warm-leaf leaf-4" d="M1415 80 Q1412 60 1420 45" stroke="#D4A88C" stroke-width="2" fill="none"/>
      </svg>
    </div>
    <div class="login-container">
      <!-- 左侧品牌区 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-logo">
            <svg width="64" height="64" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
              <circle cx="32" cy="32" r="30" fill="url(#logoGradient)" />
              <path d="M32 16C24 16 18 22 18 28C18 38 32 48 32 48C32 48 46 38 46 28C46 22 40 16 32 16Z" fill="white" fill-opacity="0.9"/>
              <circle cx="32" cy="26" r="6" fill="white" fill-opacity="0.6"/>
              <defs>
                <linearGradient id="logoGradient" x1="0" y1="0" x2="64" y2="64" gradientUnits="userSpaceOnUse">
                  <stop stop-color="#6B9B7A"/>
                  <stop offset="1" stop-color="#8FB89E"/>
                </linearGradient>
              </defs>
            </svg>
          </div>
          <h1 class="brand-title">EmoCare AI</h1>
          <p class="brand-subtitle">情绪健康助手</p>
          <p class="brand-description">
            倾听你的声音，<br/>
            陪伴你的成长。<br/>
            每一次记录，都是自我觉察的开始。
          </p>
          <div class="brand-features">
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z"/>
                  <path d="M12 16C14.2091 16 16 14.2091 16 12C16 9.79086 14.2091 8 12 8C9.79086 8 8 9.79086 8 12C8 14.2091 9.79086 16 12 16Z"/>
                </svg>
              </span>
              <span>智能情绪分析</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 21C12 21 4 14 4 9C4 5.68629 6.68629 3 10 3C11.3972 3 12.6745 3.49282 13.6563 4.3125"/>
                  <path d="M12 21C12 21 20 14 20 9C20 5.68629 17.3137 3 14 3C12.6028 3 11.3255 3.49282 10.3437 4.3125"/>
                </svg>
              </span>
              <span>专业建议指导</span>
            </div>
            <div class="feature-item">
              <span class="feature-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2"/>
                  <path d="M7 11V7C7 4.23858 9.23858 2 12 2C14.7614 2 17 4.23858 17 7V11"/>
                </svg>
              </span>
              <span>隐私安全保障</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧表单区 - 书本造型 -->
      <div class="form-section">
        <div class="form-card book-container">
          <!-- 书脊装饰 -->
          <div class="book-spine"></div>

          <!-- 书本内容 -->
          <div class="book-content">
            <!-- 装饰角花 - 左上 -->
            <svg class="corner-ornament top-left" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg">
              <path d="M5 55 L5 20 Q5 5 20 5 L55 5" stroke="url(#cornerGrad)" stroke-width="2" fill="none"/>
              <circle cx="15" cy="15" r="3" fill="url(#cornerGrad)"/>
              <path d="M5 30 Q15 30 15 20" stroke="url(#cornerGrad)" stroke-width="1" fill="none" opacity="0.5"/>
            </svg>

            <!-- 装饰角花 - 右上 -->
            <svg class="corner-ornament top-right" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg">
              <path d="M55 55 L55 20 Q55 5 40 5 L5 5" stroke="url(#cornerGrad)" stroke-width="2" fill="none"/>
              <circle cx="45" cy="15" r="3" fill="url(#cornerGrad)"/>
              <path d="M55 30 Q45 30 45 20" stroke="url(#cornerGrad)" stroke-width="1" fill="none" opacity="0.5"/>
            </svg>

            <!-- 装饰角花 - 左下 -->
            <svg class="corner-ornament bottom-left" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg">
              <path d="M5 5 L5 40 Q5 55 20 55 L55 55" stroke="url(#cornerGrad)" stroke-width="2" fill="none"/>
              <circle cx="15" cy="45" r="3" fill="url(#cornerGrad)"/>
            </svg>

            <!-- 装饰角花 - 右下 -->
            <svg class="corner-ornament bottom-right" viewBox="0 0 60 60" xmlns="http://www.w3.org/2000/svg">
              <path d="M55 5 L55 40 Q55 55 40 55 L5 55" stroke="url(#cornerGrad)" stroke-width="2" fill="none"/>
              <circle cx="45" cy="45" r="3" fill="url(#cornerGrad)"/>
            </svg>

            <!-- 渐变定义 -->
            <defs>
              <linearGradient id="cornerGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#6B9B7A"/>
                <stop offset="100%" stop-color="#8FB89E"/>
              </linearGradient>
            </defs>

            <div class="form-header">
              <h2>欢迎回来</h2>
              <p>登录您的账户，继续情绪健康之旅</p>
            </div>

            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              class="login-form"
              @submit.prevent="handleLogin"
            >
              <el-form-item prop="username" class="form-item">
                <label class="form-label">用户名</label>
                <el-input
                  v-model="form.username"
                  placeholder="请输入用户名"
                  size="large"
                  :prefix-icon="User"
                />
              </el-form-item>

              <el-form-item prop="password" class="form-item">
                <label class="form-label">密码</label>
                <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  :prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>

              <el-form-item class="form-item">
                <el-checkbox v-model="rememberMe" class="remember-checkbox">
                  记住我
                </el-checkbox>
              </el-form-item>

              <el-form-item class="form-item">
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  class="login-btn"
                  @click="handleLogin"
                >
                  登录
                </el-button>
              </el-form-item>
            </el-form>

            <div class="form-footer">
              <span>还没有账号？</span>
              <el-link type="primary" @click="$router.push('/register')">
                立即注册
              </el-link>
              <span class="footer-divider">|</span>
              <el-link type="info" :underline="false" class="forgot-link">
                忘记密码？
              </el-link>
            </div>
          </div>

          <!-- 书页边缘效果 -->
          <div class="book-pages"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const rememberMe = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await userStore.login(form.username, form.password)
      ElMessage.success('登录成功')
      router.push('/')
    } catch (error) {
      ElMessage.error(error.message || '登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
/* 登录页面主容器 */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #FAFAF8 0%, #F5E6D3 50%, #FAFAF8 100%);
  position: relative;
  overflow: hidden;
  padding: 80px 20px 40px;
}

/* ========================================
   暖系心理疗愈背景
   ======================================== */

.warm-healing-bg {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

/* 柔和暖色天空渐变 */
.warm-sky {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg,
    rgba(107, 155, 122, 0.08) 0%,
    rgba(143, 184, 158, 0.12) 25%,
    rgba(107, 155, 122, 0.15) 50%,
    rgba(143, 184, 158, 0.12) 75%,
    rgba(107, 155, 122, 0.08) 100%
  );
}

/* 添加柔和光晕装饰 */
.warm-sky::before {
  content: '';
  position: absolute;
  width: 600px;
  height: 600px;
  background: radial-gradient(circle,
    rgba(107, 155, 122, 0.25) 0%,
    rgba(143, 184, 158, 0.15) 40%,
    transparent 70%
  );
  top: -200px;
  right: -100px;
  pointer-events: none;
}

.warm-sky::after {
  content: '';
  position: absolute;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle,
    rgba(143, 184, 158, 0.2) 0%,
    rgba(107, 155, 122, 0.12) 40%,
    transparent 70%
  );
  bottom: -100px;
  left: -50px;
  pointer-events: none;
}

/* ========================================
   动态彩色泡泡
   ======================================== */
.bubbles-container {
  position: absolute;
  inset: 0;
  overflow: hidden;
}

.bubble {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 30%,
    rgba(255, 255, 255, 0.8),
    rgba(255, 229, 194, 0.3) 50%,
    rgba(248, 196, 168, 0.2) 100%
  );
  border: 1px solid rgba(255, 255, 255, 0.5);
  animation: bubble-rise linear infinite;
  box-shadow:
    inset 2px 2px 4px rgba(255, 255, 255, 0.6),
    0 2px 8px rgba(248, 168, 124, 0.15);
}

.bubble::after {
  content: '';
  position: absolute;
  width: 30%;
  height: 30%;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 50%;
  top: 15%;
  left: 20%;
  filter: blur(1px);
}

.bubble-1 {
  width: 24px;
  height: 24px;
  left: 10%;
  bottom: -30px;
  animation-duration: 14s;
  animation-delay: 0s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 229, 194, 0.9), rgba(255, 181, 167, 0.3));
}

.bubble-2 {
  width: 18px;
  height: 18px;
  left: 25%;
  bottom: -25px;
  animation-duration: 12s;
  animation-delay: 2s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 214, 125, 0.9), rgba(245, 197, 107, 0.3));
}

.bubble-3 {
  width: 28px;
  height: 28px;
  left: 40%;
  bottom: -35px;
  animation-duration: 16s;
  animation-delay: 1s;
  background: radial-gradient(circle at 30% 30%, rgba(229, 168, 192, 0.9), rgba(217, 139, 168, 0.3));
}

.bubble-4 {
  width: 16px;
  height: 16px;
  left: 55%;
  bottom: -22px;
  animation-duration: 11s;
  animation-delay: 3s;
  background: radial-gradient(circle at 30% 30%, rgba(184, 232, 212, 0.9), rgba(152, 212, 190, 0.3));
}

.bubble-5 {
  width: 22px;
  height: 22px;
  left: 70%;
  bottom: -28px;
  animation-duration: 13s;
  animation-delay: 1.5s;
  background: radial-gradient(circle at 30% 30%, rgba(168, 216, 234, 0.9), rgba(104, 184, 216, 0.3));
}

.bubble-6 {
  width: 20px;
  height: 20px;
  left: 85%;
  bottom: -26px;
  animation-duration: 15s;
  animation-delay: 2.5s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 229, 194, 0.9), rgba(248, 196, 168, 0.3));
}

.bubble-7 {
  width: 14px;
  height: 14px;
  left: 15%;
  bottom: -20px;
  animation-duration: 10s;
  animation-delay: 4s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 214, 125, 0.9), rgba(240, 180, 100, 0.3));
}

.bubble-8 {
  width: 26px;
  height: 26px;
  left: 60%;
  bottom: -32px;
  animation-duration: 17s;
  animation-delay: 0.5s;
  background: radial-gradient(circle at 30% 30%, rgba(229, 168, 192, 0.9), rgba(200, 130, 160, 0.3));
}

.bubble-9 {
  width: 12px;
  height: 12px;
  left: 80%;
  bottom: -18px;
  animation-duration: 9s;
  animation-delay: 3.5s;
  background: radial-gradient(circle at 30% 30%, rgba(184, 232, 212, 0.9), rgba(140, 200, 180, 0.3));
}

.bubble-10 {
  width: 30px;
  height: 30px;
  left: 35%;
  bottom: -38px;
  animation-duration: 18s;
  animation-delay: 5s;
  background: radial-gradient(circle at 30% 30%, rgba(168, 216, 234, 0.9), rgba(100, 170, 210, 0.3));
}

.bubble-11 {
  width: 36px;
  height: 36px;
  left: 5%;
  bottom: -45px;
  animation-duration: 20s;
  animation-delay: 1.2s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 229, 194, 0.85), rgba(255, 181, 167, 0.35));
}

.bubble-12 {
  width: 32px;
  height: 32px;
  left: 18%;
  bottom: -40px;
  animation-duration: 17s;
  animation-delay: 3.5s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 214, 125, 0.85), rgba(245, 197, 107, 0.35));
}

.bubble-13 {
  width: 40px;
  height: 40px;
  left: 32%;
  bottom: -50px;
  animation-duration: 22s;
  animation-delay: 0.8s;
  background: radial-gradient(circle at 30% 30%, rgba(229, 168, 192, 0.85), rgba(217, 139, 168, 0.35));
}

.bubble-14 {
  width: 28px;
  height: 28px;
  left: 48%;
  bottom: -35px;
  animation-duration: 15s;
  animation-delay: 4.2s;
  background: radial-gradient(circle at 30% 30%, rgba(184, 232, 212, 0.85), rgba(152, 212, 190, 0.35));
}

.bubble-15 {
  width: 34px;
  height: 34px;
  left: 62%;
  bottom: -42px;
  animation-duration: 19s;
  animation-delay: 2.5s;
  background: radial-gradient(circle at 30% 30%, rgba(168, 216, 234, 0.85), rgba(104, 184, 216, 0.35));
}

.bubble-16 {
  width: 38px;
  height: 38px;
  left: 78%;
  bottom: -48px;
  animation-duration: 21s;
  animation-delay: 1.8s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 229, 194, 0.85), rgba(248, 196, 168, 0.35));
}

.bubble-17 {
  width: 26px;
  height: 26px;
  left: 88%;
  bottom: -33px;
  animation-duration: 14s;
  animation-delay: 5.5s;
  background: radial-gradient(circle at 30% 30%, rgba(255, 214, 125, 0.85), rgba(240, 180, 100, 0.35));
}

.bubble-18 {
  width: 42px;
  height: 42px;
  left: 12%;
  bottom: -52px;
  animation-duration: 23s;
  animation-delay: 2.2s;
  background: radial-gradient(circle at 30% 30%, rgba(229, 168, 192, 0.85), rgba(200, 130, 160, 0.35));
}

.bubble-19 {
  width: 30px;
  height: 30px;
  left: 52%;
  bottom: -38px;
  animation-duration: 16s;
  animation-delay: 6s;
  background: radial-gradient(circle at 30% 30%, rgba(184, 232, 212, 0.85), rgba(140, 200, 180, 0.35));
}

.bubble-20 {
  width: 44px;
  height: 44px;
  left: 72%;
  bottom: -55px;
  animation-duration: 24s;
  animation-delay: 0.3s;
  background: radial-gradient(circle at 30% 30%, rgba(168, 216, 234, 0.85), rgba(100, 170, 210, 0.35));
}

@keyframes bubble-rise {
  0% {
    transform: translateY(0) translateX(0) scale(1);
    opacity: 0;
  }
  5% {
    opacity: 0.8;
  }
  15% {
    transform: translateY(-15vh) translateX(10px) scale(1.05);
  }
  30% {
    transform: translateY(-30vh) translateX(-5px) scale(1.1);
  }
  50% {
    transform: translateY(-50vh) translateX(15px) scale(1.08);
  }
  70% {
    transform: translateY(-70vh) translateX(-8px) scale(1.05);
  }
  85% {
    opacity: 0.6;
    transform: translateY(-85vh) translateX(5px) scale(1);
  }
  95% {
    opacity: 0.2;
  }
  100% {
    transform: translateY(-100vh) translateX(0) scale(0.9);
    opacity: 0;
  }
}

/* ========================================
   飘舞的蝴蝶
   ======================================== */
.butterflies-container {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.butterfly {
  position: absolute;
  width: 60px;
  height: 50px;
  animation: butterfly-fly ease-in-out infinite;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
}

.butterfly .wing-left,
.butterfly .wing-right {
  transform-origin: center bottom;
  animation: wing-flap 0.3s ease-in-out infinite alternate;
}

.butterfly .wing-right {
  animation-delay: 0.15s;
}

@keyframes wing-flap {
  0% {
    transform: rotateY(0deg) scaleX(1);
  }
  100% {
    transform: rotateY(60deg) scaleX(0.6);
  }
}

.butterfly-1 {
  top: 12%;
  left: -60px;
  animation-name: butterfly-path-1;
  animation-duration: 18s;
  animation-delay: 0s;
}

.butterfly-2 {
  top: 22%;
  left: -60px;
  animation-name: butterfly-path-2;
  animation-duration: 22s;
  animation-delay: 3s;
}

.butterfly-3 {
  top: 8%;
  left: -60px;
  animation-name: butterfly-path-3;
  animation-duration: 20s;
  animation-delay: 6s;
}

.butterfly-4 {
  top: 28%;
  left: -60px;
  animation-name: butterfly-path-4;
  animation-duration: 25s;
  animation-delay: 9s;
}

.butterfly-5 {
  top: 18%;
  left: -60px;
  animation-name: butterfly-path-5;
  animation-duration: 19s;
  animation-delay: 12s;
}

@keyframes butterfly-path-1 {
  0% {
    transform: translate(0, 0) rotate(5deg);
    opacity: 0;
  }
  5% {
    opacity: 1;
  }
  25% {
    transform: translate(350px, -80px) rotate(-8deg);
  }
  50% {
    transform: translate(700px, 30px) rotate(10deg);
  }
  75% {
    transform: translate(1000px, -50px) rotate(-5deg);
  }
  95% {
    opacity: 1;
  }
  100% {
    transform: translate(1500px, 20px) rotate(8deg);
    opacity: 0;
  }
}

@keyframes butterfly-path-2 {
  0% {
    transform: translate(0, 0) rotate(-5deg);
    opacity: 0;
  }
  5% {
    opacity: 1;
  }
  20% {
    transform: translate(280px, 50px) rotate(8deg);
  }
  45% {
    transform: translate(600px, -60px) rotate(-10deg);
  }
  70% {
    transform: translate(900px, 40px) rotate(6deg);
  }
  95% {
    opacity: 1;
  }
  100% {
    transform: translate(1400px, -30px) rotate(-5deg);
    opacity: 0;
  }
}

@keyframes butterfly-path-3 {
  0% {
    transform: translate(0, 0) rotate(3deg);
    opacity: 0;
  }
  5% {
    opacity: 1;
  }
  30% {
    transform: translate(450px, 70px) rotate(-6deg);
  }
  55% {
    transform: translate(800px, -90px) rotate(12deg);
  }
  80% {
    transform: translate(1100px, 50px) rotate(-8deg);
  }
  95% {
    opacity: 1;
  }
  100% {
    transform: translate(1550px, 10px) rotate(5deg);
    opacity: 0;
  }
}

@keyframes butterfly-path-4 {
  0% {
    transform: translate(0, 0) rotate(-3deg);
    opacity: 0;
  }
  5% {
    opacity: 1;
  }
  22% {
    transform: translate(320px, -40px) rotate(10deg);
  }
  48% {
    transform: translate(680px, 80px) rotate(-12deg);
  }
  72% {
    transform: translate(980px, -30px) rotate(8deg);
  }
  95% {
    opacity: 1;
  }
  100% {
    transform: translate(1350px, 60px) rotate(-6deg);
    opacity: 0;
  }
}

@keyframes butterfly-path-5 {
  0% {
    transform: translate(0, 0) rotate(6deg);
    opacity: 0;
  }
  5% {
    opacity: 1;
  }
  28% {
    transform: translate(400px, 60px) rotate(-8deg);
  }
  52% {
    transform: translate(750px, -70px) rotate(10deg);
  }
  78% {
    transform: translate(1050px, 30px) rotate(-6deg);
  }
  95% {
    opacity: 1;
  }
  100% {
    transform: translate(1480px, -20px) rotate(7deg);
    opacity: 0;
  }
}

@keyframes butterfly-fly {
  0%, 100% {
    filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
  }
  50% {
    filter: drop-shadow(0 4px 8px rgba(0,0,0,0.15));
  }
}

/* ========================================
   治愈光点 - 暖色
   ======================================== */
.warm-orb {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle,
    rgba(255, 255, 255, 0.85) 0%,
    rgba(248, 196, 168, 0.35) 50%,
    transparent 70%
  );
  filter: blur(2px);
  animation: warm-orb-float 10s ease-in-out infinite;
}

.warm-orb.orb-1 {
  width: 22px;
  height: 22px;
  top: 18%;
  left: 12%;
  animation-delay: 0s;
}

.warm-orb.orb-2 {
  width: 16px;
  height: 16px;
  top: 32%;
  right: 22%;
  animation-delay: 2.5s;
}

.warm-orb.orb-3 {
  width: 20px;
  height: 20px;
  top: 12%;
  right: 32%;
  animation-delay: 5s;
}

.warm-orb.orb-4 {
  width: 14px;
  height: 14px;
  top: 38%;
  left: 28%;
  animation-delay: 1s;
}

.warm-orb.orb-5 {
  width: 18px;
  height: 18px;
  top: 22%;
  left: 58%;
  animation-delay: 3.5s;
}

@keyframes warm-orb-float {
  0%, 100% {
    transform: translateY(0) scale(1);
    opacity: 0.65;
  }
  50% {
    transform: translateY(-18px) scale(1.12);
    opacity: 0.9;
  }
}

/* ========================================
   轻柔的彩色花瓣
   ======================================== */
.floating-petal {
  position: absolute;
  width: 12px;
  height: 16px;
  border-radius: 50% 50% 50% 0;
  animation: petal-drift linear infinite;
  opacity: 0;
}

.petal-1 {
  top: 30%;
  left: 15%;
  background: linear-gradient(135deg, rgba(255, 229, 194, 0.8), rgba(255, 214, 180, 0.6));
  animation-duration: 16s;
  animation-delay: 0s;
}

.petal-2 {
  top: 25%;
  left: 40%;
  background: linear-gradient(135deg, rgba(255, 181, 167, 0.8), rgba(248, 160, 140, 0.6));
  animation-duration: 18s;
  animation-delay: 2.5s;
}

.petal-3 {
  top: 35%;
  left: 65%;
  background: linear-gradient(135deg, rgba(240, 194, 208, 0.8), rgba(229, 168, 192, 0.6));
  animation-duration: 20s;
  animation-delay: 5s;
}

.petal-4 {
  top: 20%;
  left: 85%;
  background: linear-gradient(135deg, rgba(184, 232, 212, 0.8), rgba(152, 212, 190, 0.6));
  animation-duration: 17s;
  animation-delay: 7.5s;
}

.petal-5 {
  top: 28%;
  left: 30%;
  background: linear-gradient(135deg, rgba(168, 216, 234, 0.8), rgba(140, 200, 220, 0.6));
  animation-duration: 19s;
  animation-delay: 3.8s;
}

.petal-6 {
  top: 22%;
  left: 55%;
  background: linear-gradient(135deg, rgba(255, 245, 220, 0.8), rgba(255, 230, 200, 0.6));
  animation-duration: 21s;
  animation-delay: 9s;
}

@keyframes petal-drift {
  0% {
    transform: translate(0, 0) rotate(0deg);
    opacity: 0;
  }
  5% {
    opacity: 0.7;
  }
  25% {
    transform: translate(30px, 25vh) rotate(90deg);
    opacity: 0.75;
  }
  50% {
    transform: translate(-20px, 50vh) rotate(180deg);
    opacity: 0.7;
  }
  75% {
    transform: translate(25px, 75vh) rotate(270deg);
    opacity: 0.6;
  }
  95% {
    opacity: 0.3;
  }
  100% {
    transform: translate(-15px, 100vh) rotate(360deg);
    opacity: 0;
  }
}

/* ========================================
   前景暖色植物装饰
   ======================================== */
.warm-foreground-plants {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 80px;
  pointer-events: none;
}

.warm-flower {
  animation: flower-sway 4s ease-in-out infinite;
}

.warm-flower.flower-1 { animation-delay: 0s; }
.warm-flower.flower-2 { animation-delay: 0.8s; }
.warm-flower.flower-3 { animation-delay: 1.6s; }
.warm-flower.flower-4 { animation-delay: 2.4s; }

@keyframes flower-sway {
  0%, 100% {
    transform: rotate(-3deg) translateX(0);
  }
  50% {
    transform: rotate(3deg) translateX(2px);
  }
}

.warm-leaf {
  animation: leaf-sway 5s ease-in-out infinite;
  transform-origin: bottom center;
}

.warm-leaf.leaf-1 { animation-delay: 0s; }
.warm-leaf.leaf-2 { animation-delay: 1s; }
.warm-leaf.leaf-3 { animation-delay: 1.5s; }
.warm-leaf.leaf-4 { animation-delay: 2.5s; }

@keyframes leaf-sway {
  0%, 100% {
    transform: rotate(-4deg);
  }
  50% {
    transform: rotate(4deg);
  }
}

/* ========================================
   登录容器 - 书本造型
   ======================================== */
.login-container {
  display: flex;
  width: 100%;
  max-width: 1000px;
  min-height: 560px;
  position: relative;
  z-index: 1;
  margin: 24px;
}

/* 书本左页 - 品牌区 */
.brand-section {
  flex: 1;
  background: linear-gradient(160deg, #6B9B7A 0%, #8FB89E 100%);
  padding: 60px 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  /* 书本左页效果 */
  border-radius: 12px 0 0 12px;
  box-shadow:
    inset -8px 0 20px rgba(90, 138, 106, 0.15),
    -4px 0 8px rgba(0, 0, 0, 0.05);
}

.brand-section::before {
  content: '';
  position: absolute;
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  top: -100px;
  right: -80px;
}

.brand-section::after {
  content: '';
  position: absolute;
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  bottom: -60px;
  left: -40px;
}

.brand-content {
  position: relative;
  z-index: 1;
  color: white;
  max-width: 380px;
}

.brand-logo {
  margin-bottom: 24px;
  animation: logo-float 6s ease-in-out infinite;
}

@keyframes logo-float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.brand-title {
  font-size: 36px;
  font-weight: 700;
  color: white;
  margin-bottom: 8px;
  letter-spacing: -0.5px;
}

.brand-subtitle {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.88);
  margin-bottom: 32px;
  font-weight: 400;
}

.brand-description {
  font-size: 16px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.92);
  margin-bottom: 40px;
}

.brand-features {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 15px;
  color: rgba(255, 255, 255, 0.96);
}

.feature-icon {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.18);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.feature-icon svg {
  width: 20px;
  height: 20px;
}

/* 右侧表单区 - 书本右页 */
.form-section {
  flex: 1;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(20px);
  padding: 60px 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  /* 书本右页效果 */
  border-radius: 0 16px 16px 0;
  box-shadow:
    inset 4px 0 12px rgba(0, 0, 0, 0.03),
    0 25px 80px rgba(107, 155, 122, 0.12);
}

/* 书脊 - 位于两页之间 */
.book-spine {
  width: 16px;
  background: linear-gradient(90deg,
    #5A8A6A 0%,
    #6B9B7A 20%,
    #8FB89E 35%,
    #A8D4B0 50%,
    #8FB89E 65%,
    #6B9B7A 80%,
    #5A8A6A 100%
  );
  flex-shrink: 0;
  position: relative;
  box-shadow:
    inset 2px 0 6px rgba(0, 0, 0, 0.1),
    inset -2px 0 6px rgba(255, 255, 255, 0.2);
}

.book-spine::before {
  content: '';
  position: absolute;
  top: 40px;
  bottom: 40px;
  left: 4px;
  width: 2px;
  background: linear-gradient(180deg,
    rgba(90, 138, 106, 0.6) 0%,
    rgba(255, 255, 255, 0.4) 50%,
    rgba(90, 138, 106, 0.6) 100%
  );
}

.book-spine::after {
  content: '';
  position: absolute;
  top: 80px;
  bottom: 80px;
  left: 6px;
  width: 1px;
  background: rgba(90, 138, 106, 0.3);
}

/* 表单卡片 */
.form-card {
  position: relative;
  width: 100%;
  max-width: 380px;
}

/* 装饰角花通用样式 */
.corner-ornament {
  position: absolute;
  width: 56px;
  height: 56px;
  pointer-events: none;
  opacity: 0.6;
}

.corner-ornament.top-left {
  top: -8px;
  left: -8px;
}

.corner-ornament.top-right {
  top: -8px;
  right: -8px;
}

.corner-ornament.bottom-left {
  bottom: -8px;
  left: -8px;
}

.corner-ornament.bottom-right {
  bottom: -8px;
  right: -8px;
}

/* 书页顶部装饰线 */
.form-card::before {
  content: '';
  position: absolute;
  top: -2px;
  left: 20%;
  right: 20%;
  height: 2px;
  background: linear-gradient(90deg,
    transparent,
    rgba(107, 155, 122, 0.4),
    rgba(107, 155, 122, 0.6),
    rgba(107, 155, 122, 0.4),
    transparent
  );
}

/* 书页底部装饰线 */
.form-card::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 20%;
  right: 20%;
  height: 2px;
  background: linear-gradient(90deg,
    transparent,
    rgba(107, 155, 122, 0.4),
    rgba(107, 155, 122, 0.6),
    rgba(107, 155, 122, 0.4),
    transparent
  );
}

/* 表单头部 */
.form-header {
  margin-bottom: 36px;
  text-align: center;
  padding-top: 8px;
}

.form-header h2 {
  font-size: 26px;
  font-weight: 600;
  color: #5D4E37;
  margin-bottom: 8px;
}

.form-header p {
  font-size: 14px;
  color: #8B7355;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-item {
  margin-bottom: 0;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #5D4E37;
  margin-bottom: 8px;
}

.forgot-link {
  font-size: 13px;
}

.footer-divider {
  color: #A88B6B;
  opacity: 0.5;
  margin: 0 8px;
}

.remember-checkbox {
  --el-checkbox-font-size: 14px;
  color: #8B7355;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 10px;
  background: linear-gradient(135deg, #6B9B7A 0%, #8FB89E 100%);
  border: none;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  color: white;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(107, 155, 122, 0.45);
}

.login-btn:active {
  transform: translateY(0);
}

.form-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-top: 28px;
  color: #8B7355;
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 900px) {
  .login-container {
    flex-direction: column;
    max-width: 440px;
  }

  .brand-section {
    padding: 40px 32px;
    border-radius: 12px 12px 0 0;
  }

  .brand-description {
    display: none;
  }

  .brand-features {
    flex-direction: row;
    flex-wrap: wrap;
    gap: 12px;
  }

  .feature-item {
    font-size: 13px;
  }

  .feature-icon {
    width: 32px;
    height: 32px;
  }

  .feature-icon svg {
    width: 16px;
    height: 16px;
  }

  .form-section {
    padding: 40px 32px;
    border-radius: 0 0 12px 12px;
  }

  /* 移动端书脊隐藏 */
  .book-spine {
    display: none;
  }

  .corner-ornament {
    width: 44px;
    height: 44px;
  }

  /* 移动端隐藏背景装饰元素 */
  .warm-healing-bg {
    display: none;
  }
}

@media (max-width: 480px) {
  .login-page {
    padding: 16px;
  }

  .login-container {
    margin: 0;
    min-height: auto;
  }

  .brand-section {
    padding: 32px 24px;
    min-height: auto;
  }

  .brand-title {
    font-size: 28px;
  }

  .brand-subtitle {
    font-size: 15px;
    margin-bottom: 20px;
  }

  .form-section {
    padding: 32px 24px;
  }

  .book-content {
    padding: 36px 24px 24px;
  }

  .form-header {
    margin-bottom: 28px;
  }

  .form-header h2 {
    font-size: 22px;
  }

  .corner-ornament {
    width: 40px;
    height: 40px;
  }

  .corner-ornament.top-left {
    top: 8px;
    left: 8px;
  }

  .corner-ornament.top-right {
    top: 8px;
    right: 8px;
  }

  .corner-ornament.bottom-left {
    bottom: 8px;
    left: 8px;
  }

  .corner-ornament.bottom-right {
    bottom: 8px;
    right: 8px;
  }

  .book-pages {
    display: none;
  }
}

/* 减少动画偏好 */
@media (prefers-reduced-motion: reduce) {
  .bubble,
  .butterfly,
  .warm-orb,
  .warm-flower,
  .warm-leaf,
  .warm-lake-ripple,
  .brand-logo,
  .corner-ornament {
    animation: none !important;
  }

  .butterfly .wing-left,
  .butterfly .wing-right {
    animation: none !important;
    transform: rotateY(30deg);
  }
}
</style>
