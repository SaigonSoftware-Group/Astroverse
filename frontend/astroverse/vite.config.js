import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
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
});
