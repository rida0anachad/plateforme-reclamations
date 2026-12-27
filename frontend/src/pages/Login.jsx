import { useState } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { pageAccueil } from '../auth/roles.js';
import MessageErreur from '../components/MessageErreur.jsx';

export default function Login() {
  const { connecter, estConnecte, role, message } = useAuth();
  const location = useLocation();
  const [email, setEmail] = useState('');
  const [motDePasse, setMotDePasse] = useState('');
  const [erreur, setErreur] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  // Déjà connecté (ou connexion réussie) : on va à la page demandée, ou à l'accueil du rôle
  if (estConnecte) {
    return <Navigate to={location.state?.depuis || pageAccueil(role)} replace />;
  }

  async function soumettre(e) {
    e.preventDefault();
    setErreur(null);
    setEnvoi(true);
    try {
      await connecter(email.trim(), motDePasse);
    } catch (err) {
      setErreur(err);
      setEnvoi(false);
    }
  }

  return (
    <div className="page-auth">
      <div className="card carte-auth">
        <div className="card-body p-4 p-md-5">
          <div className="text-center mb-4">
            <i className="bi bi-shield-lock-fill display-5 text-primary" aria-hidden="true" />
            <h1 className="h3 fw-bold mt-2">SecDesk</h1>
            <p className="text-secondary mb-0">Connectez-vous pour gérer vos réclamations de sécurité</p>
          </div>

          {location.state?.inscrit && (
            <div className="alert alert-success" role="status">
              Compte créé. Vous pouvez maintenant vous connecter.
            </div>
          )}
          {message && (
            <div className="alert alert-warning" role="alert">
              {message}
            </div>
          )}
          <MessageErreur erreur={erreur} />

          <form onSubmit={soumettre} noValidate>
            <div className="mb-3">
              <label htmlFor="email" className="form-label">
                Adresse e-mail
              </label>
              <input
                id="email"
                type="email"
                className="form-control"
                autoComplete="username"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <div className="mb-4">
              <label htmlFor="motDePasse" className="form-label">
                Mot de passe
              </label>
              <input
                id="motDePasse"
                type="password"
                className="form-control"
                autoComplete="current-password"
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary w-100 py-2" disabled={envoi}>
              {envoi ? 'Connexion...' : 'Se connecter'}
            </button>
          </form>

          <p className="text-center text-secondary mt-4 mb-0">
            Pas encore de compte ? <Link to="/register">Créer un compte</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
