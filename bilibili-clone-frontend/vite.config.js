import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    host: true,
    // 修复Vite将下划线解析为空格的问题
    fs: {
      strict: false,
      allow: ['D:/zrx_design']
    }
  },
  // 禁用路径解析，直接使用原始路径
  resolve: {
    preserveSymlinks: true
  }
})
