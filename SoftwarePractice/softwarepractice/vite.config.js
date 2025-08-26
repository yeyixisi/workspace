import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve:{
    alias:{
      '@':path.resolve(__dirname,'./src'),
    },
  },
  server:{
    proxy:{
      '/sands':{
        target:'http://localhost:8081/',
        changeOrigin:true,  
        rewrite:path => path.replace(/^\/sands/, '')
      }
    },
    host: '0.0.0.0', // 允许所有网络接口访问
    port: 5173,      // 指定端口（默认5173）
    strictPort: true // 强制使用指定端口
  }
})
