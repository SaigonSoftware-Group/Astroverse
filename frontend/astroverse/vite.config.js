import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  
  // Build optimizations
  build: {
    // Enable source maps for production debugging
    sourcemap: process.env.NODE_ENV === 'development',
    
    // Optimize chunk splitting
    rollupOptions: {
      output: {
        // Manual chunk splitting for better caching
        manualChunks: {
          // Vendor chunks
          'vue-vendor': ['vue', 'vue-router', 'vuex'],
          'ui-vendor': ['lucide-vue-next'],
          'utils-vendor': ['lodash-es', 'axios'],
          
          // Chart.js separate chunk (large library)
          'chart-vendor': ['chart.js', 'vue-chartjs'],
          
          // Quill editor separate chunk (large library)
          'editor-vendor': ['quill'],
          
          // UI components
          'ui-components': [
            './src/components/ui/button',
            './src/components/ui/input',
            './src/components/ui/card',
            './src/components/ui/alert',
            './src/components/ui/popover'
          ],
          
          // Author page components
          'author-components': [
            './src/views/author/components/QuillEditor.vue',
            './src/views/author/components/NovelMetadataEditor.vue',
            './src/views/author/components/ChapterManager.vue',
            './src/views/author/components/PublishingControls.vue'
          ],
          
          // Composables
          'composables': [
            './src/composables/useAutoSave.js',
            './src/composables/useValidation.js',
            './src/composables/useVirtualScrolling.js',
            './src/composables/usePerformanceMonitoring.js'
          ]
        },
        
        // Optimize chunk file names
        chunkFileNames: (chunkInfo) => {
          const facadeModuleId = chunkInfo.facadeModuleId 
            ? chunkInfo.facadeModuleId.split('/').pop().replace(/\.\w+$/, '') 
            : 'chunk';
          return `js/${facadeModuleId}-[hash].js`;
        },
        
        // Optimize asset file names
        assetFileNames: (assetInfo) => {
          const info = assetInfo.name.split('.');
          const ext = info[info.length - 1];
          if (/\.(css)$/.test(assetInfo.name)) {
            return `css/[name]-[hash].${ext}`;
          }
          if (/\.(png|jpe?g|gif|svg|webp|ico)$/.test(assetInfo.name)) {
            return `img/[name]-[hash].${ext}`;
          }
          if (/\.(woff2?|eot|ttf|otf)$/.test(assetInfo.name)) {
            return `fonts/[name]-[hash].${ext}`;
          }
          return `assets/[name]-[hash].${ext}`;
        }
      }
    },
    
    // Optimize build performance
    target: 'esnext',
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: process.env.NODE_ENV === 'production',
        drop_debugger: process.env.NODE_ENV === 'production'
      }
    },
    
    // Chunk size warnings
    chunkSizeWarningLimit: 1000
  },
  
  // Resolve optimizations
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src'),
      '@components': resolve(__dirname, 'src/components'),
      '@views': resolve(__dirname, 'src/views'),
      '@composables': resolve(__dirname, 'src/composables'),
      '@services': resolve(__dirname, 'src/services'),
      '@utils': resolve(__dirname, 'src/utils'),
      // Fix Quill module resolution issues
      'quill$': 'quill/dist/quill.js',
      'quill/modules/toolbar$': 'quill/modules/toolbar.js',
      'quill/modules/keyboard$': 'quill/modules/keyboard.js'
    }
  },
  
  // Dependency optimization
  optimizeDeps: {
    include: [
      'vue',
      'vue-router',
      'vuex',
      'axios',
      'lodash-es',
      'lucide-vue-next',
      // Include Quill and its dependencies for proper bundling
      'quill',
      'quill/modules/toolbar',
      'quill/modules/keyboard'
    ],
    exclude: [
      // Exclude large libraries from pre-bundling to enable code splitting
      'chart.js',
      'vue-chartjs'
    ]
  },
  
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
