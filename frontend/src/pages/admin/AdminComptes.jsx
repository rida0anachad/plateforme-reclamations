import { useState } from 'react';
import { authApi } from '../../api/services.js';
import { useAuth } from '../../auth/AuthContext.jsx';
import { LIBELLES_ROLES, ROLES } from '../../auth/roles.js';
import Chargement from '../../components/Chargement.jsx';
import MessageErreur from '../../components/MessageErreur.jsx';
import { useChargement } from '../../hooks/useChargement.js';

const FORMULAIRE_VIDE = { nom: '', email: '', motDePasse: '', role: 'RESPONSABLE' };

export default function AdminComptes() {
  const { utilisateur } = useAuth();
  const { donnees: comptes, erreur: erreurChargement, chargement, recharger } = useChargement(
    authApi.utilisateurs,
  );
  const [formulaire, setFormulaire] = useState(FORMULAIRE_VIDE);
  const [erreur, setErreur] = useState(null);
  const [succes, setSucces] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  async function creer(e) {
    e.preventDefault();
    setErreur(null);
    setSucces(null);
    setEnvoi(true);
    try {
      await authApi.creerUtilisateur({
        nom: formulaire.nom.trim(),
        email: formulaire.email.trim(),
        motDePasse: formulaire.motDePasse,
        role: formulaire.role,
      });
      setSucces('Compte créé.');
      setFormulaire(FORMULAIRE_VIDE);
      recharger();
    } catch (err) {
      setErreur(err);
    } finally {
      setEnvoi(false);
    }
  }

  async function changerRole(compte, role) {
    setErreur(null);
    setSucces(null);
    try {
      await authApi.changerRole(compte.id, role);
      setSucces(`Le rôle de ${compte.nom} est maintenant « ${LIBELLES_ROLES[role]} ».`);
    } catch (err) {
      setErreur(err);
    }
    recharger();
  }

  async function supprimer(compte) {
    if (!window.confirm(`Supprimer le compte de ${compte.nom} (${compte.email}) ?`)) return;
    setErreur(null);
    setSucces(null);
    try {
      await authApi.supprimerUtilisateur(compte.id);
      setSucces('Compte supprimé.');
      recharger();
    } catch (err) {
      setErreur(err);
    }
  }

  return (
    <>
      <h1 className="h3 page-titre mb-4">Comptes</h1>
      {succes && (
        <div className="alert alert-success" role="status">
          {succes}
        </div>
      )}
      <MessageErreur erreur={erreur} />

      <div className="row g-4">
        <div className="col-xl-8">
          <div className="card">
            <div className="card-body">
              {chargement && !comptes && <Chargement />}
              <MessageErreur erreur={erreurChargement} />
              {comptes && (
                <div className="table-responsive">
                  <table className="table align-middle mb-0">
                    <thead>
                      <tr>
                        <th>N°</th>
                        <th>Nom</th>
                        <th>E-mail</th>
                        <th>Rôle</th>
                        <th className="text-end">Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {comptes.map((c) => {
                        const moi = c.id === utilisateur.id;
                        return (
                          <tr key={c.id}>
                            <td>{c.id}</td>
                            <td className="fw-semibold">
                              {c.nom} {moi && <span className="text-secondary fw-normal">(vous)</span>}
                            </td>
                            <td>{c.email}</td>
                            <td>
                              <select
                                className="form-select form-select-sm"
                                value={c.role}
                                disabled={moi}
                                aria-label={`Rôle de ${c.nom}`}
                                onChange={(e) => changerRole(c, e.target.value)}
                              >
                                {ROLES.map((r) => (
                                  <option key={r} value={r}>
                                    {LIBELLES_ROLES[r]}
                                  </option>
                                ))}
                              </select>
                            </td>
                            <td className="text-end">
                              <button
                                type="button"
                                className="btn btn-outline-danger btn-sm"
                                disabled={moi}
                                onClick={() => supprimer(c)}
                              >
                                Supprimer
                              </button>
                            </td>
                          </tr>
                        );
                      })}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="col-xl-4">
          <div className="card">
            <div className="card-body">
              <h2 className="h5 mb-3">Créer un compte</h2>
              <form onSubmit={creer} noValidate>
                <div className="mb-3">
                  <label htmlFor="compte-nom" className="form-label">
                    Nom
                  </label>
                  <input
                    id="compte-nom"
                    className="form-control"
                    maxLength={100}
                    value={formulaire.nom}
                    onChange={(e) => setFormulaire({ ...formulaire, nom: e.target.value })}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="compte-email" className="form-label">
                    E-mail
                  </label>
                  <input
                    id="compte-email"
                    type="email"
                    className="form-control"
                    maxLength={150}
                    value={formulaire.email}
                    onChange={(e) => setFormulaire({ ...formulaire, email: e.target.value })}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="compte-mdp" className="form-label">
                    Mot de passe <span className="text-secondary">(8 caractères minimum)</span>
                  </label>
                  <input
                    id="compte-mdp"
                    type="password"
                    className="form-control"
                    autoComplete="new-password"
                    value={formulaire.motDePasse}
                    onChange={(e) => setFormulaire({ ...formulaire, motDePasse: e.target.value })}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="compte-role" className="form-label">
                    Rôle
                  </label>
                  <select
                    id="compte-role"
                    className="form-select"
                    value={formulaire.role}
                    onChange={(e) => setFormulaire({ ...formulaire, role: e.target.value })}
                  >
                    {ROLES.map((r) => (
                      <option key={r} value={r}>
                        {LIBELLES_ROLES[r]}
                      </option>
                    ))}
                  </select>
                </div>
                <button type="submit" className="btn btn-primary" disabled={envoi}>
                  {envoi ? 'Création...' : 'Créer le compte'}
                </button>
              </form>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
