import { defineStore } from 'pinia'
import { userApi } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    userId: null,
    username: '',
    email: '',
    phone: '',
    emergencyContact: '',
    emergencyPhone: ''
  }),

  actions: {
    async login(username, password) {
      const res = await userApi.login({ username, password })
      localStorage.setItem('token', res.data.token)
      this.userId = res.data.userId
      await this.fetchProfile()
      return res
    },

    async fetchProfile() {
      try {
        const res = await userApi.getProfile()
        const data = res.data
        this.userId = data.id
        this.username = data.username
        this.email = data.email
        this.phone = data.phone
        this.emergencyContact = data.emergencyContact
        this.emergencyPhone = data.emergencyPhone
      } catch (error) {
        console.error('Failed to fetch profile:', error)
      }
    },

    logout() {
      localStorage.removeItem('token')
      this.$reset()
    }
  }
})