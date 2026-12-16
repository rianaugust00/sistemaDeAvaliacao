import tailwindcss from '@tailwindcss/vite'
import react from '@vitejs/plugin-react'
import path from 'node:path'
import { defineConfig } from 'vitest/config'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    // Permite importar "@/lib/utils" em vez de "../../lib/utils".
    alias: { '@': path.resolve(import.meta.dirname, 'src') },
  },
  server: {
    // Em desenvolvimento, chamadas para /api vão para o backend (evita CORS).
    proxy: { '/api': 'http://localhost:8080' },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: ['./src/test/setup.ts'],
    css: false,
  },
})
