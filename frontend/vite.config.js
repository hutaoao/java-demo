import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      // 本地开发时把 /api 代理到后端 9091，避免跨域
      '/api': {
        target: 'http://localhost:9091',
        changeOrigin: true
      }
    }
  },
  build: {
    outDir: 'dist'
  }
})
