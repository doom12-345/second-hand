import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

/**
 * Vite 配置
 * - 端口 5173：与后端 CorsConfig 约定的前端端口保持一致
 * - /api 代理到 8080：前端请求写 /api/xxx 即可，不用带域名，也不会有跨域问题
 */
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
