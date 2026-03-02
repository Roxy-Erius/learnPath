// vite.config.js
import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': '/src'
    }
  },
  server: {
    proxy: {
      '/user': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/document': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/conDocument': {
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/collab':{
        target: 'http://localhost:8085',
        changeOrigin: true
      },
      '/file':{
        target: 'http://localhost:8085',
        changeOrigin: true
      }
    }
  }
});