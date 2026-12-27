import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../api/services.js';
import MessageErreur from '../components/MessageErreur.jsx';

export default function Register() {
  const navigate = useNavigate();
  const [nom, setNom] = useState('');
  const [email, setEmail] = useState('');
  const [motDePasse, setMotDePasse] = useState('');
  const [confirmation, setConfirmation] = useState('');
  const [erreur, setErreur] = useState(null);
  const [erreurLocale, setErreurLocale] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  async function soumettre(e) {
    e.preventDefault();
    setErreur(null);
    setErreurLocale(null);

    // Contrôles de confort ; le serveur refait toutes les validations
    if (motDePasse.length < 8 || motDePasse.length > 72) {
      setErreurLocale('Le mot de passe doit contenir entre 8 et 72 caractères.');
      return;
    }
    if (motDePasse !== confirmation) {
      setErreurLocale('Les deux mots de passe ne sont pas identiques.');
      return;
    }

    setEnvoi(true);
    try {
      await authApi.register(nom.trim(), email.trim(), motDePasse);
      navigate('/login', { replace: true, state: { inscrit: true } });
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
            <i className="bi bi-person-plus-fill display-5 text-primary" aria-hidden="true" />
            <h1 className="h3 fw-bold mt-2">Créer un compte</h1>
            <p className="text-secondary mb-0">Employé ou étudiant : signalez vos problèmes de sécurité</p>
          </div>

          <MessageErreur erreur={erreur} />
          {erreurLocale && (
            <div className="alert alert-danger" role="alert">
              {erreurLocale}
            </div>
          )}

          <form onSubmit={soumettre} noValidate>
            <div className="mb-3">
              <label htmlFor="nom" className="form-label">
                Nom complet
              </label>
              <input
                id="nom"
                className="form-control"
                maxLength={100}
                value={nom}
                onChange={(e) => setNom(e.target.value)}
                required
              />
            </div>
            <div className="mb-3">
              <label htmlFor="email" className="form-label">
                Adresse e-mail
              </label>
              <input
                id="email"
                type="email"
                className="form-control"
                maxLength={150}
                autoComplete="username"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
            <div className="mb-3">
              <label htmlFor="motDePasse" className="form-label">
                Mot de passe <span className="text-secondary">(8 caractères minimum)</span>
              </label>
              <input
                id="motDePasse"
                type="password"
                className="form-control"
                autoComplete="new-password"
                value={motDePasse}
                onChange={(e) => setMotDePasse(e.target.value)}
                required
              />
            </div>
            <div className="mb-4">
              <label htmlFor="confirmation" className="form-label">
                Confirmer le mot de passe
              </label>
              <input
                id="confirmation"
                type="password"
                className="form-control"
                autoComplete="new-password"
                value={confirmation}
                onChange={(e) => setConfirmation(e.target.value)}
                required
              />
            </div>
            <button type="submit" className="btn btn-primary w-100 py-2" disabled={envoi}>
              {envoi ? 'Création...' : 'Créer mon compte'}
            </button>
          </form>

          <p className="text-center text-secondary mt-4 mb-0">
            Déjà un compte ? <Link to="/login">Se connecter</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
