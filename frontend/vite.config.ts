import { defineConfig, loadEnv } from 'vite'
import react from '@vitejs/plugin-react'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const proxy = {
    '/api': {
      target: process.env.BACKEND_URL || env.BACKEND_URL || 'http://localhost:8080',
      changeOrigin: true,
    },
  }

  return {
    plugins: [react()],
    server: { host: 'localhost', port: 5173, proxy },
    preview: { host: 'localhost', port: 4173, proxy },
  }
})
