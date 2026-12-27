import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { authApi, categorieApi, reclamationApi } from '../api/services.js';
import { useAuth } from '../auth/AuthContext.jsx';
import Chargement from '../components/Chargement.jsx';
import MessageErreur from '../components/MessageErreur.jsx';
import StatutBadge from '../components/StatutBadge.jsx';
import Timeline from '../components/Timeline.jsx';
import { useChargement } from '../hooks/useChargement.js';
import { formaterDate } from '../utils/format.js';
import { LIBELLES_STATUTS, TRANSITIONS } from '../utils/statuts.js';

// Changement de statut (ADMIN, ou RESPONSABLE affecté). L'affectation a son propre panneau.
function PanneauStatut({ reclamation, onChange }) {
  const [commentaire, setCommentaire] = useState('');
  const [erreur, setErreur] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  const options = TRANSITIONS[reclamation.statut].filter((s) => s !== 'AFFECTEE');
  if (options.length === 0) return null;

  async function appliquer(nouveauStatut) {
    setErreur(null);
    setEnvoi(true);
    try {
      await reclamationApi.changerStatut(reclamation.id, nouveauStatut, commentaire);
      setCommentaire('');
      onChange();
    } catch (err) {
      setErreur(err);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <div className="card mb-4">
      <div className="card-body">
        <h2 className="h5 mb-3">Changer le statut</h2>
        <MessageErreur erreur={erreur} />
        <div className="mb-3">
          <label htmlFor="commentaire-statut" className="form-label">
            Commentaire <span className="text-secondary">(obligatoire pour un rejet)</span>
          </label>
          <textarea
            id="commentaire-statut"
            rows={3}
            className="form-control"
            maxLength={1000}
            value={commentaire}
            onChange={(e) => setCommentaire(e.target.value)}
          />
        </div>
        <div className="d-flex flex-wrap gap-2">
          {options.map((s) => (
            <button
              key={s}
              type="button"
              className={s === 'REJETEE' ? 'btn btn-outline-danger' : 'btn btn-primary'}
              disabled={envoi}
              onClick={() => appliquer(s)}
            >
              Passer à « {LIBELLES_STATUTS[s]} »
            </button>
          ))}
        </div>
      </div>
    </div>
  );
}

// Affectation à un responsable (ADMIN, réclamation en attente)
function PanneauAffectation({ reclamation, onChange }) {
  const { donnees: responsables, erreur: erreurChargement, chargement } = useChargement(authApi.responsables);
  const [responsableId, setResponsableId] = useState('');
  const [commentaire, setCommentaire] = useState('');
  const [erreur, setErreur] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  async function affecter(e) {
    e.preventDefault();
    setErreur(null);
    setEnvoi(true);
    try {
      await reclamationApi.affecter(reclamation.id, Number(responsableId), commentaire);
      setCommentaire('');
      onChange();
    } catch (err) {
      setErreur(err);
    } finally {
      setEnvoi(false);
    }
  }

  return (
    <div className="card mb-4">
      <div className="card-body">
        <h2 className="h5 mb-3">Affecter à un responsable</h2>
        {chargement && !responsables && <Chargement />}
        <MessageErreur erreur={erreurChargement} />
        <MessageErreur erreur={erreur} />
        {responsables && responsables.length === 0 && (
          <div className="alert alert-warning mb-0">
            Aucun compte « Responsable » n'existe. Créez-en un dans Administration, Comptes.
          </div>
        )}
        {responsables && responsables.length > 0 && (
          <form onSubmit={affecter}>
            <div className="mb-3">
              <label htmlFor="responsable" className="form-label">
                Responsable
              </label>
              <select
                id="responsable"
                className="form-select"
                value={responsableId}
                onChange={(e) => setResponsableId(e.target.value)}
                required
              >
                <option value="">Choisir un responsable...</option>
                {responsables.map((r) => (
                  <option key={r.id} value={r.id}>
                    {r.nom} ({r.email})
                  </option>
                ))}
              </select>
            </div>
            <div className="mb-3">
              <label htmlFor="commentaire-affectation" className="form-label">
                Commentaire <span className="text-secondary">(facultatif)</span>
              </label>
              <textarea
                id="commentaire-affectation"
                rows={2}
                className="form-control"
                maxLength={1000}
                value={commentaire}
                onChange={(e) => setCommentaire(e.target.value)}
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={envoi || !responsableId}>
              {envoi ? 'Affectation...' : 'Affecter'}
            </button>
          </form>
        )}
      </div>
    </div>
  );
}

export default function DetailReclamation() {
  const { id } = useParams();
  const { role, utilisateur } = useAuth();
  const navigate = useNavigate();

  const { donnees, erreur, chargement, recharger } = useChargement(async () => {
    const [reclamation, historique, categories] = await Promise.all([
      reclamationApi.detail(id),
      reclamationApi.historique(id),
      categorieApi.lister(),
    ]);
    // Seul l'administrateur peut lister les comptes (pour afficher des noms plutôt que des numéros)
    let utilisateurs = [];
    if (role === 'ADMIN') {
      try {
        utilisateurs = await authApi.utilisateurs();
      } catch {
        utilisateurs = [];
      }
    }
    return { reclamation, historique, categories, utilisateurs };
  }, [id, role]);

  if (chargement && !donnees) return <Chargement />;
  if (erreur) {
    return (
      <>
        <MessageErreur erreur={erreur} />
        <Link to="/" className="btn btn-outline-primary">
          Retour
        </Link>
      </>
    );
  }
  if (!donnees) return null;

  const { reclamation: r, historique, categories, utilisateurs } = donnees;
  const nomsUtilisateurs = {};
  utilisateurs.forEach((u) => {
    nomsUtilisateurs[u.id] = u.nom;
  });
  const libelle = (uid) => {
    if (uid === utilisateur.id) return 'Vous';
    return nomsUtilisateurs[uid] ?? `Utilisateur n°${uid}`;
  };
  const categorie = categories.find((c) => c.id === r.categorieId);

  const peutChangerStatut =
    role === 'ADMIN' || (role === 'RESPONSABLE' && r.responsableId === utilisateur.id);
  const peutAffecter = role === 'ADMIN' && r.statut === 'EN_ATTENTE';

  return (
    <>
      <div className="mb-3">
        <button type="button" className="btn btn-link p-0 text-decoration-none" onClick={() => navigate(-1)}>
          <i className="bi bi-arrow-left" aria-hidden="true" /> Retour
        </button>
      </div>
      <div className="d-flex flex-wrap align-items-center gap-3 mb-4">
        <h1 className="h3 page-titre mb-0">Réclamation n°{r.id}</h1>
        <StatutBadge statut={r.statut} />
      </div>

      <div className="row g-4">
        <div className="col-lg-7">
          <div className="card mb-4">
            <div className="card-body">
              <h2 className="h5">{r.titre}</h2>
              <p className="description-texte mt-3">{r.description}</p>
              <hr />
              <dl className="row mb-0">
                <dt className="col-sm-4 text-secondary fw-normal">Catégorie</dt>
                <dd className="col-sm-8">{categorie?.nom ?? `Catégorie n°${r.categorieId}`}</dd>
                <dt className="col-sm-4 text-secondary fw-normal">Déposée le</dt>
                <dd className="col-sm-8">{formaterDate(r.dateCreation)}</dd>
                <dt className="col-sm-4 text-secondary fw-normal">Auteur</dt>
                <dd className="col-sm-8">{libelle(r.utilisateurId)}</dd>
                <dt className="col-sm-4 text-secondary fw-normal">Responsable</dt>
                <dd className="col-sm-8 mb-0">
                  {r.responsableId ? libelle(r.responsableId) : 'Pas encore affectée'}
                </dd>
              </dl>
            </div>
          </div>

          {peutAffecter && <PanneauAffectation reclamation={r} onChange={recharger} />}
          {peutChangerStatut && <PanneauStatut reclamation={r} onChange={recharger} />}
        </div>

        <div className="col-lg-5">
          <div className="card">
            <div className="card-body">
              <h2 className="h5 mb-4">Historique</h2>
              <Timeline lignes={historique} libelleActeur={libelle} />
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
