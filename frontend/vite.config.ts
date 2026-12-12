import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    // Em dev, o frontend chama "/api/..." e o Vite repassa para o Spring.
    // Assim não há problema de CORS (o navegador vê tudo como mesma origem).
    proxy: {
      '/api': 'http://localhost:8082',
    },
  },
})
