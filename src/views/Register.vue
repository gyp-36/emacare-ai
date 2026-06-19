<template>
  <div class="register-page">
    <!-- 背景装饰 blobs -->
    <div class="bg-blobs">
      <div class="blob blob-1"></div>
      <div class="blob blob-2"></div>
      <div class="blob blob-3"></div>
    </div>

    <!-- 动态泡泡 -->
    <div class="bubbles">
      <div class="bubble bubble-1"></div>
      <div class="bubble bubble-2"></div>
      <div class="bubble bubble-3"></div>
      <div class="bubble bubble-4"></div>
      <div class="bubble bubble-5"></div>
      <div class="bubble bubble-6"></div>
      <div class="bubble bubble-7"></div>
      <div class="bubble bubble-8"></div>
    </div>

    <!-- 植物装饰 - 左侧（大尺寸） -->
    <div class="plant plant-left">
      <svg width="180" height="260" viewBox="0 0 180 260" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M55 220 L65 255 L115 255 L125 220 Z" fill="#E8A87C" opacity="0.7"/>
        <ellipse cx="90" cy="220" rx="40" ry="10" fill="#D49A6E" opacity="0.7"/>
        <path d="M70 230 L70 248" stroke="#C48A6C" stroke-width="2" opacity="0.4"/>
        <path d="M90 230 L90 248" stroke="#C48A6C" stroke-width="2" opacity="0.4"/>
        <path d="M110 230 L110 248" stroke="#C48A6C" stroke-width="2" opacity="0.4"/>
        <path d="M90 220 L90 140" stroke="#6B9B7A" stroke-width="5" stroke-linecap="round"/>
        <path d="M90 170 Q50 130 70 80 Q90 110 90 170" fill="#8FB89E" opacity="0.75"/>
        <path d="M90 170 Q55 135 73 88" stroke="#6B9B7A" stroke-width="1.5" stroke-linecap="round" fill="none" opacity="0.5"/>
        <path d="M90 150 Q130 110 110 60 Q90 95 90 150" fill="#6B9B7A" opacity="0.65"/>
        <path d="M90 150 Q128 115 112 68" stroke="#8FB89E" stroke-width="1.5" stroke-linecap="round" fill="none" opacity="0.4"/>
        <path d="M90 185 Q45 155 60 105 Q80 140 90 185" fill="#8FB89E" opacity="0.6"/>
        <path d="M90 175 Q135 145 120 95 Q100 130 90 175" fill="#6B9B7A" opacity="0.55"/>
        <circle cx="90" cy="65" r="18" fill="#E8A87C" opacity="0.8"/>
        <circle cx="90" cy="65" r="10" fill="#D49A6E" opacity="0.9"/>
        <circle cx="90" cy="65" r="4" fill="#FFF" opacity="0.6"/>
        <circle cx="68" cy="85" r="7" fill="#E8A87C" opacity="0.6"/>
        <circle cx="112" cy="75" r="5" fill="#D49A6E" opacity="0.5"/>
        <circle cx="62" cy="95" r="2.5" fill="#FFF" opacity="0.5"/>
        <circle cx="105" cy="85" r="2" fill="#FFF" opacity="0.4"/>
      </svg>
    </div>

    <!-- 植物装饰 - 右侧（仙人掌加大） -->
    <div class="plant plant-right">
      <svg width="140" height="240" viewBox="0 0 140 240" fill="none" xmlns="http://www.w3.org/2000/svg">
        <path d="M70 240 L62 80 Q55 45 70 32 Q85 45 78 80 L70 240Z" fill="#6B9B7A" opacity="0.7"/>
        <path d="M68 65 L68 230" stroke="#8FB89E" stroke-width="1.5" opacity="0.3"/>
        <path d="M72 65 L72 230" stroke="#8FB89E" stroke-width="1.5" opacity="0.3"/>
        <path d="M64 105 Q30 90 30 55 Q45 48 52 60 Q58 72 64 105" fill="#8FB89E" opacity="0.6"/>
        <path d="M35 70 L45 70" stroke="#6B9B7A" stroke-width="1.5" opacity="0.5"/>
        <path d="M37 82 L47 82" stroke="#6B9B7A" stroke-width="1.5" opacity="0.5"/>
        <path d="M76 88 Q105 72 105 38 Q95 30 88 42 Q80 54 76 88" fill="#8FB89E" opacity="0.6"/>
        <path d="M100 55 L100 63" stroke="#6B9B7A" stroke-width="1.5" opacity="0.5"/>
        <path d="M98 68 L98 76" stroke="#6B9B7A" stroke-width="1.5" opacity="0.5"/>
        <circle cx="70" cy="25" r="10" fill="#E8A87C" opacity="0.75"/>
        <circle cx="70" cy="25" r="5" fill="#D49A6E" opacity="0.85"/>
        <circle cx="70" cy="25" r="2" fill="#FFF" opacity="0.6"/>
        <circle cx="32" cy="50" r="6" fill="#E8A87C" opacity="0.65"/>
        <circle cx="32" cy="50" r="3" fill="#D49A6E" opacity="0.75"/>
        <circle cx="102" cy="38" r="5" fill="#E8A87C" opacity="0.6"/>
        <circle cx="102" cy="38" r="2.5" fill="#D49A6E" opacity="0.7"/>
        <circle cx="66" cy="55" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="74" cy="72" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="66" cy="90" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="74" cy="108" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="66" cy="126" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="74" cy="144" r="1.5" fill="#8FB89E" opacity="0.8"/>
        <circle cx="66" cy="162" r="1.5" fill="#8FB89E" opacity="0.8"/>
      </svg>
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

    <!-- 可爱的小猫 -->
    <div class="pet pet-cat">
      <svg width="120" height="140" viewBox="0 0 140 160" fill="none" xmlns="http://www.w3.org/2000/svg">
        <ellipse cx="70" cy="120" rx="35" ry="28" fill="#F5E6D3" opacity="0.7"/>
        <path d="M105 105 Q130 75 120 45 Q115 35 110 40" stroke="#E8D4C4" stroke-width="7" stroke-linecap="round" fill="none" opacity="0.6"/>
        <circle cx="70" cy="55" r="32" fill="#F5E6D3" opacity="0.8"/>
        <path d="M42 38 L52 15 L62 36 Z" fill="#F5E6D3" opacity="0.8"/>
        <path d="M78 36 L88 15 L98 38 Z" fill="#F5E6D3" opacity="0.8"/>
        <path d="M46 36 L52 22 L58 35 Z" fill="#E8A87C" opacity="0.5"/>
        <path d="M82 35 L88 22 L94 36 Z" fill="#E8A87C" opacity="0.5"/>
        <path d="M52 52 Q56 48 60 52" stroke="#6B9B7A" stroke-width="2" stroke-linecap="round" fill="none"/>
        <path d="M80 52 Q84 48 88 52" stroke="#6B9B7A" stroke-width="2" stroke-linecap="round" fill="none"/>
        <path d="M67 62 L70 66 L73 62 Z" fill="#E8A87C" opacity="0.8"/>
        <path d="M63 70 Q70 76 77 70" stroke="#D49A6E" stroke-width="2" stroke-linecap="round" fill="none"/>
        <path d="M35 55 L50 57" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <path d="M33 63 L50 63" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <path d="M35 71 L50 67" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <path d="M105 55 L90 57" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <path d="M107 63 L90 63" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <path d="M105 71 L90 67" stroke="#D49A6E" stroke-width="1.5" stroke-linecap="round" opacity="0.6"/>
        <ellipse cx="48" cy="64" rx="5" ry="3" fill="#E8A87C" opacity="0.35"/>
        <ellipse cx="92" cy="64" rx="5" ry="3" fill="#E8A87C" opacity="0.35"/>
        <ellipse cx="52" cy="138" rx="10" ry="7" fill="#F5E6D3" opacity="0.75"/>
        <ellipse cx="88" cy="138" rx="10" ry="7" fill="#F5E6D3" opacity="0.75"/>
        <circle cx="50" cy="140" r="2" fill="#E8A87C" opacity="0.5"/>
        <circle cx="54" cy="140" r="2" fill="#E8A87C" opacity="0.5"/>
        <circle cx="86" cy="140" r="2" fill="#E8A87C" opacity="0.5"/>
        <circle cx="90" cy="140" r="2" fill="#E8A87C" opacity="0.5"/>
        <path d="M60 25 Q55 18 60 16 Q65 18 60 25" fill="#E8A87C" opacity="0.7"/>
        <path d="M80 25 Q75 18 80 16 Q85 18 80 25" fill="#E8A87C" opacity="0.7"/>
        <circle cx="70" cy="23" r="4" fill="#D49A6E" opacity="0.8"/>
      </svg>
    </div>

    <div class="register-container">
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
                  <stop stop-color="#E8A87C"/>
                  <stop offset="1" stop-color="#F5C5A0"/>
                </linearGradient>
              </defs>
            </svg>
          </div>
          <h1 class="brand-title">EmoCare AI</h1>
          <p class="brand-subtitle">情绪健康助手</p>
          <p class="brand-description">
            开启您的情绪健康之旅。<br/>每一次记录，都是自我觉察的开始。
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
                  <path d="M19 14C20.49 12.54 22 10.79 22 8.5C22 5.46 19.54 3 16.5 3C15.08 3 13.77 3.53 12.77 4.41L12 5.12L11.23 4.41C10.23 3.53 8.92 3 7.5 3C4.46 3 2 5.46 2 8.5C2 10.79 3.51 12.54 5 14"/>
                  <path d="M12 15L12 21"/>
                  <path d="M9 18L15 18"/>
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
                <stop offset="0%" stop-color="#E8A87C"/>
                <stop offset="100%" stop-color="#D4956A"/>
              </linearGradient>
            </defs>

            <div class="form-header">
              <h2>创建账户</h2>
              <p>加入我们，开始情绪健康之旅</p>
            </div>

            <el-form
              ref="formRef"
              :model="form"
              :rules="rules"
              class="register-form"
              @submit.prevent="handleRegister"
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

              <el-form-item prop="email" class="form-item">
                <label class="form-label">邮箱</label>
                <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱"
                  size="large"
                  :prefix-icon="Message"
                />
              </el-form-item>

              <el-form-item prop="password" class="form-item">
                <label class="form-label">密码</label>
                <el-input
                  v-model="form.password"
                  type="password"
                  placeholder="请输入密码（至少6个字符）"
                  size="large"
                  :prefix-icon="Lock"
                  show-password
                />
              </el-form-item>

              <el-form-item prop="confirmPassword" class="form-item">
                <label class="form-label">确认密码</label>
                <el-input
                  v-model="form.confirmPassword"
                  type="password"
                  placeholder="请再次输入密码"
                  size="large"
                  :prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleRegister"
                />
              </el-form-item>

              <el-form-item class="form-item">
                <el-button
                  type="primary"
                  size="large"
                  :loading="loading"
                  class="register-btn"
                  @click="handleRegister"
                >
                  注册
                </el-button>
              </el-form-item>

              <el-form-item class="form-item agreement-item">
                <el-checkbox v-model="agreeTerms" class="agreement-checkbox">
                  我已阅读并同意
                  <el-link type="primary" :underline="false">服务条款</el-link>
                  和
                  <el-link type="primary" :underline="false">隐私政策</el-link>
                </el-checkbox>
              </el-form-item>
            </el-form>

            <div class="form-footer">
              <span>已有账号？</span>
              <el-link type="primary" @click="$router.push('/login')">
                立即登录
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
import { User, Lock, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/user'

const router = useRouter()

const formRef = ref()
const loading = ref(false)
const agreeTerms = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  if (!agreeTerms.value) {
    ElMessage.warning('请阅读并同意服务条款和隐私政策')
    return
  }

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      await userApi.register({
        username: form.username,
        email: form.email,
        password: form.password
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (error) {
      ElMessage.error(error.message || '注册失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(160deg, #FAFAF8 0%, #F5E6D3 50%, #FAFAF8 100%);
  position: relative;
  overflow: hidden;
}

/* 背景装饰 blobs */
.bg-blobs {
  position: absolute;
  inset: 0;
  overflow: hidden;
  pointer-events: none;
}

.blob {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}

.blob-1 {
  width: 500px;
  height: 500px;
  background: linear-gradient(135deg, rgba(232, 168, 124, 0.3) 0%, rgba(245, 197, 107, 0.2) 100%);
  top: -150px;
  right: -100px;
}

.blob-2 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, rgba(232, 168, 124, 0.25) 0%, rgba(245, 230, 211, 0.2) 100%);
  bottom: -100px;
  left: -50px;
}

.blob-3 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, rgba(255, 181, 167, 0.2) 0%, rgba(232, 168, 124, 0.15) 100%);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

/* 动态泡泡 */
.bubbles {
  position: absolute;
  inset: 0;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.bubble {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.8), rgba(255, 229, 194, 0.3));
  border: 1px solid rgba(255, 255, 255, 0.5);
}

.bubble::after {
  content: '';
  position: absolute;
  width: 30%;
  height: 30%;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 50%;
  top: 15%;
  left: 20%;
}

.bubble-1 {
  width: 80px;
  height: 80px;
  left: 10%;
  bottom: -80px;
  animation: float-up 12s ease-in-out infinite;
}

.bubble-2 {
  width: 50px;
  height: 50px;
  left: 25%;
  bottom: -50px;
  animation: float-up 10s ease-in-out infinite 2s;
}

.bubble-3 {
  width: 35px;
  height: 35px;
  left: 40%;
  bottom: -35px;
  animation: float-up 14s ease-in-out infinite 1s;
}

.bubble-4 {
  width: 60px;
  height: 60px;
  left: 55%;
  bottom: -60px;
  animation: float-up 11s ease-in-out infinite 3s;
}

.bubble-5 {
  width: 45px;
  height: 45px;
  left: 70%;
  bottom: -45px;
  animation: float-up 13s ease-in-out infinite 0.5s;
}

.bubble-6 {
  width: 55px;
  height: 55px;
  left: 85%;
  bottom: -55px;
  animation: float-up 9s ease-in-out infinite 4s;
}

.bubble-7 {
  width: 30px;
  height: 30px;
  left: 15%;
  bottom: -30px;
  animation: float-up 15s ease-in-out infinite 2.5s;
}

.bubble-8 {
  width: 40px;
  height: 40px;
  left: 60%;
  bottom: -40px;
  animation: float-up 12s ease-in-out infinite 1.5s;
}

@keyframes float-up {
  0% {
    transform: translateY(0) translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 0.7;
  }
  90% {
    opacity: 0.7;
  }
  100% {
    transform: translateY(-110vh) translateX(20px);
    opacity: 0;
  }
}

/* 植物装饰 */
.plant {
  position: absolute;
  pointer-events: none;
  z-index: 0;
}

.plant-left {
  left: 10px;
  bottom: 20px;
  animation: sway 4s ease-in-out infinite;
}

.plant-right {
  right: 10px;
  bottom: 20px;
  animation: sway 5s ease-in-out infinite reverse;
}

@keyframes sway {
  0%, 100% { transform: rotate(-2deg); }
  50% { transform: rotate(2deg); }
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

/* 小猫宠物 */
.pet {
  position: absolute;
  pointer-events: none;
  z-index: 1;
}

.pet-cat {
  bottom: 60px;
  left: 180px;
  animation: pet-bounce 3s ease-in-out infinite;
}

@keyframes pet-bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}


/* 容器布局 - 书本造型 */
.register-container {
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
  background: linear-gradient(160deg, #E8A87C 0%, #F5C5A0 100%);
  padding: 60px 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  /* 书本左页效果 */
  border-radius: 12px 0 0 12px;
  box-shadow:
    inset -8px 0 20px rgba(180, 120, 80, 0.15),
    -4px 0 8px rgba(0, 0, 0, 0.05);
}

.brand-section::before {
  content: '';
  position: absolute;
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
  top: -100px;
  right: -80px;
}

.brand-section::after {
  content: '';
  position: absolute;
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.06);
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
  animation: float 6s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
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
  color: rgba(255, 255, 255, 0.85);
  margin-bottom: 32px;
  font-weight: 400;
}

.brand-description {
  font-size: 16px;
  line-height: 1.8;
  color: rgba(255, 255, 255, 0.9);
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
  color: rgba(255, 255, 255, 0.95);
}

.feature-icon {
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.15);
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
  /* 书本右页效果 */
  border-radius: 0 16px 16px 0;
  box-shadow:
    inset 4px 0 12px rgba(0, 0, 0, 0.03),
    0 25px 80px rgba(232, 168, 124, 0.12);
}

/* 书脊 - 位于两页之间 */
.book-spine {
  width: 16px;
  background: linear-gradient(90deg,
    #C4855A 0%,
    #D4956A 20%,
    #E8A87C 35%,
    #F5C5A0 50%,
    #E8A87C 65%,
    #D4956A 80%,
    #C4855A 100%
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
    rgba(180, 120, 80, 0.6) 0%,
    rgba(255, 255, 255, 0.4) 50%,
    rgba(180, 120, 80, 0.6) 100%
  );
}

.book-spine::after {
  content: '';
  position: absolute;
  top: 80px;
  bottom: 80px;
  left: 6px;
  width: 1px;
  background: rgba(180, 120, 80, 0.3);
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
    rgba(232, 168, 124, 0.4),
    rgba(232, 168, 124, 0.6),
    rgba(232, 168, 124, 0.4),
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
    rgba(232, 168, 124, 0.4),
    rgba(232, 168, 124, 0.6),
    rgba(232, 168, 124, 0.4),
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

.register-form {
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

.agreement-item {
  margin-top: 8px;
}

.agreement-checkbox {
  --el-checkbox-font-size: 14px;
  color: #8B7355;
}

.register-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 500;
  border-radius: 10px;
  background: linear-gradient(135deg, #E8A87C 0%, #F5C5A0 100%);
  border: none;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  color: white;
}

.register-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(232, 168, 124, 0.45);
}

.register-btn:active {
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
  .register-container {
    flex-direction: column;
    max-width: 480px;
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
  .bg-blobs,
  .bubbles,
  .plant,
  .butterflies-container,
  .pet {
    display: none;
  }
}

@media (max-width: 480px) {
  .register-page {
    padding: 16px;
  }

  .register-container {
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