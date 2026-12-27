import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Le port 5173 est FIXE : c'est la seule origine autorisée par le CORS de la Gateway.
// Avec strictPort, Vite refuse de démarrer si le port est pris (au lieu de passer à 5174,
// ce qui ferait refuser toutes les requêtes par la Gateway).
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});
