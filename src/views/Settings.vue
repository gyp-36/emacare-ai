<template>
  <div class="settings-page">
    <!-- 页级标题 + 主题切换(右上角) -->
    <div class="book-header-bar">
      <div class="bar-title">
        <el-icon :size="28" class="bar-title-icon"><Notebook /></el-icon>
        <span class="bar-title-text">我的档案之书</span>
      </div>
      <div class="theme-toggle" role="radiogroup" aria-label="主题切换">
        <button
          class="t-btn"
          :class="{ active: theme === 'light' }"
          :aria-pressed="theme === 'light'"
          aria-label="浅色模式"
          title="浅色模式"
          @click="setTheme('light')"
        >
          <el-icon :size="20" class="t-icon"><Sunny /></el-icon>
        </button>
        <button
          class="t-btn"
          :class="{ active: theme === 'dark' }"
          :aria-pressed="theme === 'dark'"
          aria-label="深色模式"
          title="深色模式"
          @click="setTheme('dark')"
        >
          <el-icon :size="20" class="t-icon"><Moon /></el-icon>
        </button>
        <button
          class="t-btn"
          :class="{ active: theme === 'auto' }"
          :aria-pressed="theme === 'auto'"
          aria-label="跟随系统"
          title="跟随系统"
          @click="setTheme('auto')"
        >
          <el-icon :size="20" class="t-icon"><Setting /></el-icon>
        </button>
      </div>
    </div>

    <!-- 个人信息之书 -->
    <div class="book-container" :class="{ 'book-expanded': isEditing }">
      <!-- 装饰元素 -->
      <div class="book-decorations">
        <svg class="decoration butterfly butterfly-1" viewBox="0 0 50 50" @mouseenter="flutterButterfly">
          <path d="M25 15 Q15 5 10 15 Q5 25 15 25 Q10 35 15 45 Q25 40 25 30 Q25 40 35 45 Q40 35 35 25 Q45 25 40 15 Q35 5 25 15" fill="var(--book-butterfly)" opacity="0.7"/>
        </svg>
        <svg class="decoration leaf leaf-1" viewBox="0 0 40 40">
          <path d="M20 5 Q35 15 30 30 Q20 35 10 30 Q5 15 20 5" fill="var(--book-leaf)" opacity="0.4"/>
          <path d="M20 8 Q20 20 15 28" stroke="var(--book-leaf-dark)" stroke-width="1" fill="none" opacity="0.5"/>
        </svg>
        <svg class="decoration leaf leaf-2" viewBox="0 0 40 40">
          <path d="M20 5 Q35 15 30 30 Q20 35 10 30 Q5 15 20 5" fill="var(--book-leaf)" opacity="0.4"/>
          <path d="M20 8 Q20 20 25 28" stroke="var(--book-leaf-dark)" stroke-width="1" fill="none" opacity="0.5"/>
        </svg>
        <svg class="decoration flower flower-1" viewBox="0 0 40 40">
          <circle cx="20" cy="20" r="5" fill="var(--book-flower-center)"/>
          <ellipse cx="20" cy="8" rx="4" ry="6" fill="var(--book-flower-petal)" opacity="0.7"/>
          <ellipse cx="20" cy="32" rx="4" ry="6" fill="var(--book-flower-petal)" opacity="0.7"/>
          <ellipse cx="8" cy="20" rx="6" ry="4" fill="var(--book-flower-petal)" opacity="0.7"/>
          <ellipse cx="32" cy="20" rx="6" ry="4" fill="var(--book-flower-petal)" opacity="0.7"/>
        </svg>
        <svg class="decoration leaf leaf-3" viewBox="0 0 40 40">
          <path d="M20 5 Q35 15 30 30 Q20 35 10 30 Q5 15 20 5" fill="var(--book-leaf)" opacity="0.3"/>
        </svg>
        <svg class="decoration leaf leaf-4" viewBox="0 0 40 40">
          <path d="M20 5 Q35 15 30 30 Q20 35 10 30 Q5 15 20 5" fill="var(--book-leaf)" opacity="0.3"/>
        </svg>
      </div>

      <!-- 书籍内容 -->
      <div class="book-content">
        <!-- 左页 - 基础信息 -->
        <div class="book-page book-page-left">
          <div class="page-inner">
            <!-- 头像 -->
            <div class="avatar-section">
              <div class="avatar-wrapper" @click="triggerAvatarUpload" v-if="!isEditing">
                <img v-if="form.avatar" :src="form.avatar" alt="头像" class="avatar-image"/>
                <div v-else class="avatar-placeholder">{{ getInitials(form.username) }}</div>
                <div class="avatar-overlay">
                  <span>更换</span>
                </div>
              </div>
              <div class="avatar-wrapper avatar-preview" v-else>
                <img v-if="tempForm.avatar" :src="tempForm.avatar" alt="头像" class="avatar-image"/>
                <div v-else class="avatar-placeholder">{{ getInitials(tempForm.username) }}</div>
              </div>
              <input type="file" ref="avatarInput" @change="handleAvatarChange" accept="image/*" style="display: none"/>
            </div>

            <!-- 基础信息 section -->
            <div class="section-title">
              <el-icon :size="16" class="section-icon"><Notebook /></el-icon>
              <span>基础信息</span>
            </div>

            <!-- 姓名 -->
            <div class="info-row">
              <label class="info-label">姓名</label>
              <div class="info-value" v-if="!isEditing">{{ form.username || '未设置' }}</div>
              <input v-else type="text" v-model="tempForm.username" class="info-input" placeholder="请输入姓名"/>
            </div>

            <!-- 真实姓名 -->
            <div class="info-row">
              <label class="info-label">真实姓名</label>
              <div class="info-value" v-if="!isEditing">{{ form.realName || '未设置' }}</div>
              <input v-else type="text" v-model="tempForm.realName" class="info-input" placeholder="请输入真实姓名"/>
            </div>

            <!-- 性别 -->
            <div class="info-row">
              <label class="info-label">性别</label>
              <div class="info-value" v-if="!isEditing">{{ getGenderText(form.gender) }}</div>
              <div class="gender-selector" v-else>
                <label class="radio-item">
                  <input type="radio" v-model="tempForm.gender" :value="Gender.UNDEFINED"/>
                  <span class="radio-label">保密</span>
                </label>
                <label class="radio-item">
                  <input type="radio" v-model="tempForm.gender" :value="Gender.MALE"/>
                  <span class="radio-label">男</span>
                </label>
                <label class="radio-item">
                  <input type="radio" v-model="tempForm.gender" :value="Gender.FEMALE"/>
                  <span class="radio-label">女</span>
                </label>
              </div>
            </div>

            <!-- 生日 -->
            <div class="info-row">
              <label class="info-label">生日</label>
              <div class="info-value" v-if="!isEditing">{{ form.birthDate || '-' }}</div>
              <input v-else type="date" v-model="tempForm.birthDate" class="info-input"/>
            </div>

            <!-- 城市 -->
            <div class="info-row">
              <label class="info-label">城市</label>
              <div class="info-value" v-if="!isEditing">{{ form.city || '-' }}</div>
              <input v-else type="text" v-model="tempForm.city" class="info-input" placeholder="请输入所在城市"/>
            </div>

            <!-- 个人简介 -->
            <div class="info-row info-row-signature">
              <label class="info-label">个人简介</label>
              <div class="info-value signature-value" v-if="!isEditing">{{ form.bio || '-' }}</div>
              <textarea v-else v-model="tempForm.bio" class="info-input signature-input" placeholder="请输入个人简介(最多 500 字)" rows="2" maxlength="500"/>
            </div>
          </div>
        </div>

        <!-- 书脊 -->
        <div class="book-spine">
          <div class="spine-decoration">
            <svg viewBox="0 0 30 300" class="vine-pattern">
              <path d="M15 0 Q5 75 15 150 Q25 225 15 300" stroke="var(--book-spine-vine)" stroke-width="2" fill="none" opacity="0.3"/>
              <path d="M10 45 Q5 55 10 65" stroke="var(--book-spine-vine)" stroke-width="1" fill="none" opacity="0.3"/>
              <path d="M20 120 Q25 130 20 140" stroke="var(--book-spine-vine)" stroke-width="1" fill="none" opacity="0.3"/>
              <path d="M10 195 Q5 205 10 215" stroke="var(--book-spine-vine)" stroke-width="1" fill="none" opacity="0.3"/>
              <path d="M20 255 Q25 265 20 275" stroke="var(--book-spine-vine)" stroke-width="1" fill="none" opacity="0.3"/>
            </svg>
          </div>
          <div class="spine-text">档案</div>
        </div>

        <!-- 右页 - 联系方式 / 紧急联系人 -->
        <div class="book-page book-page-right">
          <div class="page-inner">
            <!-- 联系方式 section -->
            <div class="section-title">
              <el-icon :size="16" class="section-icon"><Phone /></el-icon>
              <span>联系方式</span>
            </div>

            <!-- 手机号 -->
            <div class="info-row">
              <label class="info-label">📱 手机号</label>
              <div class="info-value" v-if="!isEditing">
                <span>{{ maskPhone(form.phone) }}</span>
              </div>
              <input v-else type="tel" v-model="tempForm.phone" class="info-input" placeholder="请输入手机号"/>
            </div>

            <!-- 邮箱 -->
            <div class="info-row">
              <label class="info-label">✉️ 邮箱</label>
              <div class="info-value" v-if="!isEditing">
                <span>{{ maskEmail(form.email) }}</span>
              </div>
              <input v-else type="email" v-model="tempForm.email" class="info-input" placeholder="请输入邮箱"/>
            </div>

            <!-- 紧急联系人 section -->
            <div class="section-title section-title--spaced">
              <el-icon :size="16" class="section-icon"><Warning /></el-icon>
              <span>紧急联系人</span>
            </div>

            <!-- 紧急联系人 -->
            <div class="info-row">
              <label class="info-label">👤 联系人</label>
              <div class="info-value" v-if="!isEditing && form.emergencyContact">
                <span>{{ form.emergencyContact }}</span>
              </div>
              <div class="info-value empty-value" v-else-if="!isEditing">
                <span>-</span>
              </div>
              <input v-else type="text" v-model="tempForm.emergencyContact" class="info-input" placeholder="请输入联系人姓名"/>
            </div>

            <!-- 紧急联系人电话 -->
            <div class="info-row">
              <label class="info-label">📞 联系电话</label>
              <div class="info-value" v-if="!isEditing && form.emergencyPhone">
                <span>{{ maskPhone(form.emergencyPhone) }}</span>
              </div>
              <div class="info-value empty-value" v-else-if="!isEditing">
                <span>-</span>
              </div>
              <input v-else type="tel" v-model="tempForm.emergencyPhone" class="info-input" placeholder="请输入联系人电话"/>
            </div>

            <!-- 危机预警提示 -->
            <div class="warning-tip" v-if="form.emergencyContact">
              <span class="warning-icon">⚠️</span>
              <span class="warning-text">危机预警已启用</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 编辑按钮 -->
      <div class="book-footer">
        <button class="edit-btn" @click="handleEdit" v-if="!isEditing">
          <svg class="edit-icon" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
          </svg>
          <span>修改信息</span>
        </button>
        <div class="edit-actions" v-else>
          <button class="cancel-btn" @click="handleCancel">取消</button>
          <button class="save-btn" @click="handleSave" :disabled="saving">
            {{ saving ? '保存中...' : '保存修改' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import { Notebook, Sunny, Moon, Setting, Phone, Warning } from '@element-plus/icons-vue'

const userStore = useUserStore()

// 状态
const isEditing = ref(false)
const saving = ref(false)
const theme = ref('light')
const avatarInput = ref(null)

// 表单数据
const form = reactive({
  username: '',
  realName: '',
  gender: null,
  birthDate: '',
  city: '',
  bio: '',
  phone: '',
  email: '',
  avatar: '',
  emergencyContact: '',
  emergencyPhone: ''
})

const tempForm = reactive({...form})

// 生命周期
onMounted(async () => {
  await userStore.fetchProfile()
  loadFormData()
  // 加载保存的主题
  const savedTheme = localStorage.getItem('theme')
  if (savedTheme) {
    theme.value = savedTheme
    setTheme(savedTheme)
  }
})

// 加载表单数据
const loadFormData = () => {
  form.username = userStore.username || ''
  form.realName = userStore.realName || ''
  form.gender = userStore.gender ?? null
  form.birthDate = userStore.birthDate || ''
  form.bio = userStore.bio || ''
  form.city = userStore.city || ''
  form.phone = userStore.phone || ''
  form.email = userStore.email || ''
  form.avatar = userStore.avatar || ''
  form.emergencyContact = userStore.emergencyContact || ''
  form.emergencyPhone = userStore.emergencyPhone || ''
}

// 工具函数
const getInitials = (name) => {
  if (!name) return '?'
  return name.charAt(0).toUpperCase()
}

const Gender = { UNDEFINED: 0, MALE: 1, FEMALE: 2 }
const GENDER_TEXT_MAP = { 0: '保密', 1: '男', 2: '女' }

const getGenderText = (gender) => GENDER_TEXT_MAP[gender] || '-'

const maskPhone = (phone) => {
  if (!phone) return '-'
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const maskEmail = (email) => {
  if (!email) return '-'
  return email.replace(/(.{2}).*(@.*)/, '$1***$2')
}

// 编辑操作
const handleEdit = () => {
  Object.assign(tempForm, form)
  isEditing.value = true
}

const handleCancel = () => {
  isEditing.value = false
}

const handleSave = async () => {
  saving.value = true
  try {
    await userApi.updateProfile({
      username: tempForm.username,
      realName: tempForm.realName,
      gender: tempForm.gender,
      birthDate: tempForm.birthDate,
      city: tempForm.city,
      bio: tempForm.bio,
      phone: tempForm.phone,
      email: tempForm.email,
      emergencyContact: tempForm.emergencyContact,
      emergencyPhone: tempForm.emergencyPhone
    })
    Object.assign(form, tempForm)
    await userStore.fetchProfile()
    isEditing.value = false
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 头像上传
const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarChange = async (e) => {
  const file = e.target.files?.[0]
  // 清空 input，允许重复选择同一文件
  e.target.value = ''
  if (!file) return

  if (!file.type.startsWith('image/')) {
    ElMessage.warning('请选择图片文件')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过2MB')
    return
  }

  try {
    const res = await userApi.uploadAvatar(file)
    const avatarUrl = res?.data
    if (avatarUrl) {
      tempForm.avatar = avatarUrl
      form.avatar = avatarUrl
      ElMessage.success('头像上传成功')
    }
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// 蝴蝶动画
const flutterButterfly = (e) => {
  e.currentTarget.classList.add('fluttering')
  setTimeout(() => {
    e.currentTarget.classList.remove('fluttering')
  }, 2000)
}

// 主题切换
const setTheme = (newTheme) => {
  theme.value = newTheme
  document.documentElement.setAttribute('data-theme', newTheme)
  localStorage.setItem('theme', newTheme)
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Ma+Shan+Zheng&family=ZCOOL+XiaoWei&family=Noto+Serif+SC:wght@400;600&display=swap');

.settings-page {
  width: 100%;
  height: calc(100vh - 0px);
  max-height: 100vh;
  padding: var(--spacing-unit);
  position: relative;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* ===== 页级标题 + 主题切换(右上角) ===== */
.book-header-bar {
  flex: 0 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 16px;
  margin-bottom: 16px;
  min-height: 56px;
}

.bar-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-title-icon {
  color: var(--book-title);
}

.bar-title-text {
  font-family: 'Ma Shan Zheng', 'ZCOOL XiaoWei', 'Noto Serif SC', cursive;
  font-size: 28px;
  font-weight: 400;
  color: var(--book-title);
  letter-spacing: 4px;
  text-shadow: 2px 2px 4px rgba(139, 115, 85, 0.2);
}

.theme-toggle {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(10px);
  border: 1px solid var(--book-border-light);
  border-radius: 999px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.theme-toggle .t-btn {
  width: 40px;
  height: 40px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  border: none;
  background: transparent;
  color: var(--book-text-secondary);
  cursor: pointer;
  transition: background 0.2s ease, color 0.2s ease, transform 0.2s ease;
}

.theme-toggle .t-btn:hover {
  background: rgba(107, 155, 122, 0.15);
  color: var(--color-primary);
  transform: scale(1.08);
}

.theme-toggle .t-btn.active {
  background: var(--color-primary);
  color: #fff;
  box-shadow: 0 2px 8px rgba(107, 155, 122, 0.4);
}

.theme-toggle .t-btn:focus-visible {
  outline: 2px solid var(--color-primary);
  outline-offset: 2px;
}

/* ===== 书籍容器 ===== */
.book-container {
  position: relative;
  flex: 1 1 auto;
  display: flex;
  flex-direction: column;
  width: min(80vw, 1400px);
  max-height: calc(100vh - 120px);
  margin: 0 auto;
  background: linear-gradient(145deg, var(--book-bg) 0%, var(--book-bg-light) 100%);
  border: 4px solid var(--book-border);
  border-radius: 12px 24px 24px 12px;
  padding: 32px;
  box-shadow:
    0 20px 60px rgba(139, 115, 85, 0.3),
    inset 0 0 40px rgba(139, 115, 85, 0.08);
  overflow: hidden;
}

.book-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(circle at 20% 80%, rgba(107, 155, 122, 0.08) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(232, 168, 124, 0.08) 0%, transparent 50%);
  pointer-events: none;
}

/* 书籍装饰元素 */
.book-decorations {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
}

.decoration {
  position: absolute;
}

.butterfly {
  width: 60px;
  height: 60px;
  top: 30px;
  right: 40px;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.butterfly:hover {
  transform: scale(1.15);
}

.butterfly.fluttering {
  animation: flutter 0.5s ease-in-out 4;
}

@keyframes flutter {
  0%, 100% { transform: translateX(0) rotate(0deg); }
  25% { transform: translateX(8px) rotate(8deg); }
  75% { transform: translateX(-8px) rotate(-8deg); }
}

.leaf {
  width: 52px;
  height: 52px;
  animation: float 4s ease-in-out infinite;
}

.leaf-1 { top: 30px; left: 26px; animation-delay: 0s; }
.leaf-2 { bottom: 100px; left: 30px; animation-delay: 1s; }
.leaf-3 { bottom: 30px; right: 50px; animation-delay: 2s; }
.leaf-4 { top: 50%; right: 26px; animation-delay: 0.5s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-10px) rotate(4deg); }
}

.flower {
  width: 46px;
  height: 46px;
}

.flower-1 {
  top: 50%;
  right: -8px;
  animation: sway 3s ease-in-out infinite;
}

@keyframes sway {
  0%, 100% { transform: rotate(-8deg); }
  50% { transform: rotate(8deg); }
}

/* 书籍内容 */
.book-content {
  display: flex;
  gap: 0;
  position: relative;
  z-index: 1;
  flex: 1 1 auto;
  min-height: 0;
}

.book-page {
  flex: 1 1 0;
  display: flex;
  flex-direction: column;
  background: rgba(255, 255, 255, 0.75);
  padding: 28px 36px;
  position: relative;
  overflow: hidden;
  min-height: 0;
}

.book-page-left {
  border-radius: 12px 0 0 12px;
  border-right: none;
  max-width: 45%;
}

.book-page-right {
  border-radius: 0 12px 12px 0;
  border-left: 2px dashed var(--book-border-light);
  max-width: 55%;
}

.page-inner {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 书脊 */
.book-spine {
  width: 50px;
  flex: 0 0 50px;
  background: linear-gradient(90deg, var(--book-spine-dark) 0%, var(--book-spine) 50%, var(--book-spine-dark) 100%);
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  box-shadow:
    inset -4px 0 12px rgba(0, 0, 0, 0.2),
    4px 0 10px rgba(0, 0, 0, 0.1);
}

.spine-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
}

.vine-pattern {
  width: 100%;
  height: 100%;
}

.spine-text {
  writing-mode: vertical-rl;
  text-orientation: mixed;
  font-family: 'Noto Serif SC', serif;
  font-size: 16px;
  color: rgba(255, 255, 255, 0.6);
  letter-spacing: 6px;
  font-weight: 600;
}

/* 头像 */
.avatar-section {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

.avatar-wrapper {
  width: 130px;
  height: 130px;
  border-radius: 50%;
  overflow: hidden;
  position: relative;
  cursor: pointer;
  border: 4px solid var(--book-border);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s ease;
}

.avatar-wrapper:hover {
  transform: scale(1.05);
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  color: white;
  font-family: 'Noto Serif SC', serif;
  font-size: 56px;
  font-weight: 600;
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;
  color: white;
  font-family: 'Noto Serif SC', serif;
  font-size: 16px;
}

.avatar-preview {
  cursor: default;
}

/* 信息行 */
.info-row {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-row-signature {
  margin-top: 0;
}

.info-label {
  font-family: 'Noto Serif SC', serif;
  font-size: 14px;
  color: var(--book-label);
  letter-spacing: 1px;
}

.info-value {
  font-family: 'Noto Serif SC', serif;
  font-size: 18px;
  color: var(--book-text);
  line-height: 1.4;
  word-break: break-word;
}

.empty-value {
  color: var(--book-label);
}

.signature-value {
  font-style: italic;
  color: var(--book-text-secondary);
}

.info-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--book-border-light);
  border-radius: 10px;
  font-family: 'Noto Serif SC', serif;
  font-size: 17px;
  background: rgba(255, 255, 255, 0.9);
  color: var(--book-text);
  transition: border-color 0.2s, box-shadow 0.2s;
}

.info-input:focus {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px rgba(107, 155, 122, 0.15);
}

.signature-input {
  resize: vertical;
  min-height: 60px;
  max-height: 100px;
}

/* 性别选择 */
.gender-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.radio-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.radio-item input {
  width: 18px;
  height: 18px;
  accent-color: var(--color-primary);
}

.radio-label {
  font-family: 'Noto Serif SC', serif;
  font-size: 15px;
  color: var(--book-text);
}

/* ===== 章节标题 ===== */
.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 4px 0 0;
  padding-bottom: 6px;
  border-bottom: 1.5px solid var(--book-border-light);
  position: relative;
}

.section-title::after {
  content: '';
  position: absolute;
  left: 0;
  bottom: -1.5px;
  width: 32px;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
}

.section-title .section-icon {
  color: var(--color-primary);
  flex-shrink: 0;
}

.section-title span {
  font-family: 'Noto Serif SC', serif;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 3px;
  color: var(--book-title);
}

.section-title--spaced {
  margin-top: 18px;
}

/* 警告提示 */
.warning-tip {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: rgba(232, 196, 104, 0.2);
  border-radius: 10px;
  font-family: 'Noto Serif SC', serif;
  font-size: 14px;
  margin-top: 8px;
}

.warning-icon {
  font-size: 18px;
}

.warning-text {
  color: #B8860B;
}

/* 书籍底部按钮 */
.book-footer {
  display: flex;
  justify-content: center;
  margin-top: 24px;
  flex: 0 0 auto;
  position: relative;
  z-index: 1;
}

.edit-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 36px;
  background: linear-gradient(135deg, var(--color-primary), #5A8A69);
  color: white;
  border: none;
  border-radius: 30px;
  font-family: 'Noto Serif SC', serif;
  font-size: 17px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 6px 20px rgba(107, 155, 122, 0.4);
}

.edit-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 30px rgba(107, 155, 122, 0.5);
}

.edit-icon {
  width: 20px;
  height: 20px;
}

.edit-actions {
  display: flex;
  gap: 16px;
}

.cancel-btn,
.save-btn {
  padding: 12px 32px;
  border-radius: 25px;
  font-family: 'Noto Serif SC', serif;
  font-size: 16px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.cancel-btn {
  background: transparent;
  border: 2px solid var(--book-border);
  color: var(--book-text-secondary);
}

.cancel-btn:hover {
  background: rgba(0, 0, 0, 0.05);
}

.save-btn {
  background: linear-gradient(135deg, var(--color-primary), #5A8A69);
  border: none;
  color: white;
  box-shadow: 0 4px 16px rgba(107, 155, 122, 0.4);
}

.save-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(107, 155, 122, 0.5);
}

.save-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* ===== CSS 变量 ===== */
:root {
  /* 书籍主题色 */
  --book-bg: #FDF5E6;
  --book-bg-light: #FFFAF0;
  --book-border: #8B7355;
  --book-border-light: #D4C4A8;
  --book-title: #5D4E37;
  --book-text: #3D3425;
  --book-text-secondary: #6B5D4D;
  --book-label: #9B8B7B;
  --book-spine: #A0826D;
  --book-spine-dark: #8B7355;
  --book-spine-vine: #C4B59D;
  --book-butterfly: #E8A87C;
  --book-leaf: #8FB89E;
  --book-leaf-dark: #6B9B7A;
  --book-flower-petal: #F5B7C5;
  --book-flower-center: #F7DC6F;
}

/* 响应式 */
@media (max-width: 768px) {
  /* 移动端解除滚动锁,允许页面自然滚动 */
  .settings-page {
    height: auto;
    min-height: 100%;
    overflow: auto;
  }

  .book-container {
    padding: 20px;
    max-height: none;
  }

  .book-content {
    flex-direction: column;
  }

  .book-page-left,
  .book-page-right {
    max-width: 100%;
    border-radius: 12px;
  }

  .book-page-left {
    border-right: none;
    border-bottom: 2px dashed var(--book-border-light);
  }

  .book-spine {
    width: 100%;
    height: 30px;
    flex: 0 0 30px;
  }

  .spine-text {
    writing-mode: horizontal-tb;
    letter-spacing: 4px;
  }

  .vine-pattern {
    display: none;
  }

  /* 页级 header bar 在移动端收紧 */
  .book-header-bar {
    padding: 4px 8px;
    margin-bottom: 8px;
    min-height: 48px;
  }

  .bar-title {
    gap: 8px;
    flex: 1 1 auto;
    min-width: 0;
  }

  .bar-title-text {
    font-size: 18px;
    letter-spacing: 1px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .bar-title-icon {
    font-size: 20px;
  }

  /* 主题切换按钮在移动端缩小 */
  .theme-toggle {
    padding: 4px;
    gap: 4px;
  }

  .theme-toggle .t-btn {
    width: 32px;
    height: 32px;
  }

  /* 移动端头像缩小,避免占满首屏 */
  .avatar-wrapper {
    width: 110px;
    height: 110px;
  }

  .avatar-placeholder {
    font-size: 44px;
  }
}
</style>
