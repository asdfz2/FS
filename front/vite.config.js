import { defineConfig } from 'vitest/config'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import { resolve } from 'path'

export default defineConfig({
  plugins: [
    vue(),
    AutoImport({
      resolvers: [ElementPlusResolver()],
      dts: false
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: false
    })
  ],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    },
    extensions: ['.mjs', '.js', '.ts', '.jsx', '.tsx', '.json', '.vue']
  },
  build: {
    rollupOptions: {
      output: {
        // 只把 Vue 运行时单独分包（几乎不变、长缓存）；echarts/element-plus 交给
        // Rollup 自然分包，实测手动合并会冲破体积门禁且降低按需加载粒度
        manualChunks(id) {
          if (/node_modules[\\/]vue[\\/]/.test(id) || /node_modules[\\/]vue-router[\\/]/.test(id)) return 'vendor-vue'
        }
      }
    }
  },
  server: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        configure: (proxy) => {
          proxy.on('error', () => {
            console.log('[proxy] Backend down, API requests will fail, frontend shows fallback page')
          })
        }
      }
    }
  },
  test: {
    environment: 'happy-dom',
    css: true,
    server: {
      deps: {
        inline: ['element-plus']
      }
    },
    include: ['tests/**/*.test.js'],
    coverage: {
      provider: 'v8',
      reporter: ['text-summary'],
      include: ['src/**/*.{js,vue}'],
      exclude: ['src/main.js', 'src/icons/**']
    }
  }
})
