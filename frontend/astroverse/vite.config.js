import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import viteCompression from 'vite-plugin-compression'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    viteCompression({
      algorithm: 'gzip',
      ext: '.gz',
    }),
    viteCompression({
      algorithm: 'brotliCompress',
      ext: '.br',
    })
  ],
  server: {
    watch: {
      usePolling: true,
    },
    proxy: {
      '/api/v1': {
        target: process.env.VITE_BACKEND_URL || 'http://localhost:8080', // Backend URL
        changeOrigin: true, // Thay đổi origin của yêu cầu thành backend
        // rewrite: (path) => path.replace(/^\/api/, ''), // Xóa tiền tố "/api" nếu cần
        configure: (proxy, options) => {
          proxy.on('proxyReq', (proxyReq, req, res) => {
            console.log('Proxying request:', req.url);
          });
        },
      },
    },
  },
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'vendor': ['vue', 'vue-router', 'vuex'],
          'ui': ['@headlessui/vue', 'radix-vue', 'naive-ui'],
          'charts': ['chart.js', 'vue-chartjs'],
          'editor': ['quill', '@vueup/vue-quill'],
        }
      }
    }
  }
});
