import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  // Relative asset paths so the built site also works when opened from a folder
  base: './',
  server: { port: 5173 },
});
