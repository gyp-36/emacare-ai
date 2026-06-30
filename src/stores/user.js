import { defineStore } from 'pinia'
import { userApi } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: null,
    username: '',
    email: '',
    phone: '',
    avatar: '',
    realName: '',
    gender: null,
    birthDate: null,
    bio: '',
    city: '',
    emergencyContact: '',
    emergencyPhone: ''
  }),

  actions: {
    // 登录
    async login(username, password) {
      const res = await userApi.login({ username, password })
      const token = res.data
      if (token) {
        localStorage.setItem('token', token)
      }
      await this.fetchProfile()
      return res
    },

    // 获取用户信息
    async fetchProfile() {
      try {
        const res = await userApi.getProfile()
        const data = res.data
        this.userId = data.id
        this.username = data.username
        this.email = data.email
        this.phone = data.phone
        this.avatar = data.avatar || ''
        this.realName = data.realName || ''
        this.gender = data.gender ?? null
        this.birthDate = data.birthDate || null
        this.bio = data.bio || ''
        this.city = data.city || ''
        this.emergencyContact = data.emergencyContact
        this.emergencyPhone = data.emergencyPhone
      } catch (error) {
        console.error('Failed to fetch profile:', error)
      }
    },

    // 登出
    async logout() {
      try {
        await userApi.logout()
      } catch (error) {
        console.error('Logout failed:', error)
      } finally {
        localStorage.removeItem('token')
        this.$reset()
      }
    }
  }
})
