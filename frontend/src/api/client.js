import { API_URL } from '../config.js';

// Erreur renvoyée par l'API : { status, erreur, details? }
export class ApiError extends Error {
  constructor(status, message, details = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.details = details;
  }
}

let lireToken = () => null;
let surNonAutorise = () => {};

// Branché une seule fois par AuthProvider
export function configurerClient({ getToken, onUnauthorized }) {
  lireToken = getToken;
  surNonAutorise = onUnauthorized;
}

export async function requete(chemin, { method = 'GET', corps, authentifie = true } = {}) {
  const entetes = { Accept: 'application/json' };
  if (corps !== undefined) entetes['Content-Type'] = 'application/json';

  const token = authentifie ? lireToken() : null;
  if (token) entetes.Authorization = `Bearer ${token}`;

  let reponse;
  try {
    reponse = await fetch(`${API_URL}${chemin}`, {
      method,
      headers: entetes,
      body: corps !== undefined ? JSON.stringify(corps) : undefined,
    });
  } catch {
    throw new ApiError(0, "Impossible de joindre le serveur. Vérifiez que la Gateway (port 8080) est démarrée.");
  }

  if (reponse.status === 204) return null;

  let donnees = null;
  if ((reponse.headers.get('content-type') || '').includes('json')) {
    try {
      donnees = await reponse.json();
    } catch {
      donnees = null;
    }
  }

  if (!reponse.ok) {
    // 401 avec un token envoyé : session expirée ou token invalide -> déconnexion
    if (reponse.status === 401 && token) surNonAutorise();
    const message = (donnees && donnees.erreur) || `Erreur ${reponse.status}`;
    throw new ApiError(reponse.status, message, donnees ? donnees.details || null : null);
  }
  return donnees;
}
