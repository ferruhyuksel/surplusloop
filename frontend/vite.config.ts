import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    // Backend dosya adreslerini göreli verir (/api/files/{id}); dev'de bunları backend'e yönlendir.
    proxy: { '/api': 'http://localhost:8080' },
  },
});
