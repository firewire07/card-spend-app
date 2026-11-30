import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  // One .env at the repo root for Compose and Vite. Vite only exposes variables starting with VITE_.
  envDir: '../..',
  server: {
    // The Google Maps key is restricted to this origin, so never fall back to another port.
    port: 5173,
    strictPort: true,
    proxy: {
      // Same origin as in Docker (nginx does this there), so the API needs no CORS setup.
      '/api': 'http://localhost:8080',
    },
  },
})
