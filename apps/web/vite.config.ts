import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  resolve: {
    // Read the "@/*" alias from tsconfig, so it is defined in one place for tsc, Vite and Vitest.
    tsconfigPaths: true,
  },
  build: {
    rolldownOptions: {
      output: {
        // Libraries change less often than our code. In their own chunks, the browser keeps them cached
        // across deploys, and no single chunk grows past Vite's 500 kB warning.
        codeSplitting: {
          groups: [
            { name: 'vendor-mui', test: /node_modules[\\/](@mui|@emotion)/ },
            { name: 'vendor-react', test: /node_modules[\\/](react|react-dom|react-router|scheduler)[\\/]/ },
            { name: 'vendor-redux', test: /node_modules[\\/](@reduxjs|react-redux|redux|immer|reselect)[\\/]/ },
          ],
        },
      },
    },
  },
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
