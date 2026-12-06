import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  // Gäller bara `npm run dev`. I produktion sköter nginx /api-proxyn.
  server: {
    proxy: { '/api': 'http://localhost:8080' },
  },
})
