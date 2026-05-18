import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import ElementPlus from 'unplugin-element-plus/vite'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver(
          { importStyle: 'sass' }
      )],
    }),
    Components({
      resolvers: [ElementPlusResolver(
          { importStyle: 'sass' }
      )],
    }),
    ElementPlus({
      useSource: true,
    }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  css: {
    preprocessorOptions: {
      scss: {
        additionalData: `
          @use "@/assets/css/index.scss" as *;
        `,
      }
    }
  },
  // 添加开发服务器配置
  server: {
    port: 3000,
    proxy: {
      '^/api': {
        target: 'http://localhost:9090',
        changeOrigin: true
      },
      '^/user/wechat': {
        target: 'http://localhost:9090',
        changeOrigin: true
      }
    }
  },
  // 生产环境移除console.log和debugger
  build: {
    minify: 'esbuild',
    esbuild: {
      drop: ['console', 'debugger']
    }
  }
})
