// Adresse de la Gateway. Modifiable avec la variable VITE_API_URL (fichier .env).
export const API_URL = (import.meta.env.VITE_API_URL || 'http://localhost:8080').replace(/\/+$/, '');

// Clé de stockage de la session. sessionStorage : effacé à la fermeture de l'onglet.
export const STORAGE_KEY = 'secdesk_session';
