import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': '/src'
    }
  },
  server: {
    port: 3000,
    proxy: {
      '/user': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/conversation': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/emotion': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/report': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      '/emocare': {
        target: 'http://localhost:9000',
        changeOrigin: true
      }
    }
  }
})