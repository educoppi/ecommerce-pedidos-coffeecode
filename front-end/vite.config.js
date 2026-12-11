import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'

// https://vite.dev/config/
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, '.', '')
  return {
    plugins: [react()],
    server: {
      port: 5173,
      // Encaminha as chamadas /api para o Back-end Spring Boot (evita problemas de CORS).
      // Para usar outra porta: BACKEND_URL=http://localhost:8081 npm run dev
      proxy: {
        '/api': env.BACKEND_URL || 'http://localhost:8080',
      },
    },
  }
})
