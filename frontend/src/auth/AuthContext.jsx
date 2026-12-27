import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { authApi } from '../api/services.js';
import { configurerClient } from '../api/client.js';
import { STORAGE_KEY } from '../config.js';

const AuthContext = createContext(null);

function lireSession() {
  try {
    const brut = sessionStorage.getItem(STORAGE_KEY);
    return brut ? JSON.parse(brut) : null;
  } catch {
    return null;
  }
}

// Le rôle stocké ici sert UNIQUEMENT à afficher les bons menus.
// La sécurité réelle est assurée par la Gateway (JWT) et par les services.
export function AuthProvider({ children }) {
  const [session, setSession] = useState(lireSession); // { token, utilisateur }
  const [message, setMessage] = useState(null);
  // Vrai après un clic sur « Déconnexion » : on ne mémorise alors pas la page quittée
  const [deconnexionVolontaire, setDeconnexionVolontaire] = useState(false);
  const sessionRef = useRef(session);

  useEffect(() => {
    sessionRef.current = session;
  }, [session]);

  useEffect(() => {
    configurerClient({
      getToken: () => sessionRef.current?.token ?? null,
      onUnauthorized: () => {
        sessionStorage.removeItem(STORAGE_KEY);
        setSession(null);
        setMessage('Votre session a expiré. Veuillez vous reconnecter.');
      },
    });
  }, []);

  const connecter = useCallback(async (email, motDePasse) => {
    const reponse = await authApi.login(email, motDePasse);
    const nouvelle = { token: reponse.token, utilisateur: reponse.utilisateur };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(nouvelle));
    setMessage(null);
    setDeconnexionVolontaire(false);
    setSession(nouvelle);
    return nouvelle.utilisateur;
  }, []);

  const deconnecter = useCallback(() => {
    sessionStorage.removeItem(STORAGE_KEY);
    setSession(null);
    setMessage(null);
    setDeconnexionVolontaire(true);
  }, []);

  const valeur = useMemo(
    () => ({
      utilisateur: session?.utilisateur ?? null,
      role: session?.utilisateur?.role ?? null,
      estConnecte: Boolean(session?.token),
      message,
      deconnexionVolontaire,
      connecter,
      deconnecter,
    }),
    [session, message, deconnexionVolontaire, connecter, deconnecter],
  );

  return <AuthContext.Provider value={valeur}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const contexte = useContext(AuthContext);
  if (!contexte) throw new Error('useAuth doit être utilisé dans un AuthProvider');
  return contexte;
}
