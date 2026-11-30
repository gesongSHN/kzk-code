/**
 * 文件作用：Vite 开发服务器配置。
 * /api 请求统一代理到本地 Spring Boot 8080 端口，浏览器不直接跨域访问后端。
 */
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    host: 'localhost',
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
