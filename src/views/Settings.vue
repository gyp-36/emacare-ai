<template>
  <div class="settings-page">
    <h1>个人设置</h1>

    <!-- 基本信息 -->
    <div class="settings-card">
      <div class="card-header">
        <span>👤</span>
        <h2>基本信息</h2>
      </div>

      <el-form :model="form" label-width="100px">
        <el-form-item label="头像">
          <div class="avatar-upload">
            <div class="avatar-preview">👤</div>
            <el-button size="small">更换头像</el-button>
          </div>
        </el-form-item>

        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>

        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>

        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSaveProfile">
            保存修改
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 紧急联系人 -->
    <div class="settings-card">
      <div class="card-header">
        <span>📞</span>
        <h2>紧急联系人</h2>
      </div>

      <el-form :model="emergencyForm" label-width="100px">
        <el-form-item label="联系人姓名">
          <el-input v-model="emergencyForm.name" />
        </el-form-item>

        <el-form-item label="联系电话">
          <el-input v-model="emergencyForm.phone" />
        </el-form-item>

        <el-form-item>
          <div class="warning-tip">
            <span>⚠️</span>
            <p>当检测到危机风险时，系统将通知此联系人</p>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button @click="handleSaveEmergency">
            保存
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { userApi } from '@/api/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()

const form = reactive({
  username: '',
  email: '',
  phone: ''
})

const emergencyForm = reactive({
  name: '',
  phone: ''
})

// 组件挂载时加载用户数据
onMounted(async () => {
  await userStore.fetchProfile()

  form.username = userStore.username || ''
  form.email = userStore.email || ''
  form.phone = userStore.phone || ''

  emergencyForm.name = userStore.emergencyContact || ''
  emergencyForm.phone = userStore.emergencyPhone || ''
})

const handleSaveProfile = async () => {
  try {
    await userApi.updateProfile({
      username: form.username,
      email: form.email,
      phone: form.phone
    })
    await userStore.fetchProfile()
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const handleSaveEmergency = async () => {
  try {
    await userApi.setEmergencyContact({
      emergencyContact: emergencyForm.name,
      emergencyPhone: emergencyForm.phone
    })
    await userStore.fetchProfile()
    ElMessage.success('紧急联系人已保存')
  } catch (error) {
    ElMessage.error('保存失败')
  }
}
</script>

<style scoped>
.settings-page {
  padding: var(--spacing-unit);
  max-width: 600px;
}

.settings-page h1 {
  margin-bottom: var(--spacing-unit);
}

.settings-card {
  background: var(--color-surface);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
  padding: var(--spacing-unit);
  margin-bottom: var(--spacing-unit);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: var(--spacing-unit);
  padding-bottom: var(--spacing-unit);
  border-bottom: 1px solid var(--color-border);
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.avatar-preview {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.warning-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #FFF8E1;
  border-radius: var(--radius-button);
  color: #F57C00;
  font-size: var(--font-size-small);
}
</style>