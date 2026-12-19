import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// The proxy sends every /api request from React (port 5173) to Spring Boot (port 8080),
// so the browser thinks they're the same site and the login cookie just works.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
