import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { categorieApi } from '../api/services.js';
import { useChargement } from '../hooks/useChargement.js';
import { formaterDate } from '../utils/format.js';
import { LIBELLES_STATUTS, STATUTS } from '../utils/statuts.js';
import Chargement from './Chargement.jsx';
import MessageErreur from './MessageErreur.jsx';
import StatutBadge from './StatutBadge.jsx';

// Tableau de réclamations réutilisé par : mes réclamations, espace responsable, espace admin
export default function ListeReclamations({
  titre,
  sousTitre,
  chargeur,
  actions,
  montrerPersonnes = false,
  messageVide = 'Aucune réclamation.',
}) {
  const [filtre, setFiltre] = useState('');

  const { donnees, erreur, chargement } = useChargement(async () => {
    const [reclamations, categories] = await Promise.all([chargeur(), categorieApi.lister()]);
    return { reclamations, categories };
  }, [chargeur]);

  const nomsCategories = useMemo(() => {
    const noms = {};
    (donnees?.categories ?? []).forEach((c) => {
      noms[c.id] = c.nom;
    });
    return noms;
  }, [donnees]);

  const lignes = (donnees?.reclamations ?? []).filter((r) => !filtre || r.statut === filtre);

  return (
    <>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h1 className="h3 page-titre mb-1">{titre}</h1>
          {sousTitre && <p className="text-secondary mb-0">{sousTitre}</p>}
        </div>
        <div>{actions}</div>
      </div>

      <div className="card">
        <div className="card-body">
          <div className="d-flex justify-content-end mb-3">
            <label className="d-flex align-items-center gap-2 text-secondary small">
              Statut
              <select
                className="form-select form-select-sm"
                value={filtre}
                onChange={(e) => setFiltre(e.target.value)}
                aria-label="Filtrer par statut"
              >
                <option value="">Tous</option>
                {STATUTS.map((s) => (
                  <option key={s} value={s}>
                    {LIBELLES_STATUTS[s]}
                  </option>
                ))}
              </select>
            </label>
          </div>

          {chargement && !donnees && <Chargement />}
          <MessageErreur erreur={erreur} />
          {donnees && lignes.length === 0 && (
            <p className="text-secondary text-center py-4 mb-0">{messageVide}</p>
          )}
          {donnees && lignes.length > 0 && (
            <div className="table-responsive">
              <table className="table align-middle mb-0">
                <thead>
                  <tr>
                    <th>N°</th>
                    <th>Titre</th>
                    <th>Catégorie</th>
                    <th>Statut</th>
                    {montrerPersonnes && <th>Auteur</th>}
                    {montrerPersonnes && <th>Responsable</th>}
                    <th>Créée le</th>
                    <th className="text-end">Action</th>
                  </tr>
                </thead>
                <tbody>
                  {lignes.map((r) => (
                    <tr key={r.id}>
                      <td>{r.id}</td>
                      <td className="fw-semibold">{r.titre}</td>
                      <td>{nomsCategories[r.categorieId] ?? `Catégorie n°${r.categorieId}`}</td>
                      <td>
                        <StatutBadge statut={r.statut} />
                      </td>
                      {montrerPersonnes && <td>Utilisateur n°{r.utilisateurId}</td>}
                      {montrerPersonnes && (
                        <td>{r.responsableId ? `Responsable n°${r.responsableId}` : '—'}</td>
                      )}
                      <td>{formaterDate(r.dateCreation)}</td>
                      <td className="text-end">
                        <Link to={`/reclamations/${r.id}`} className="btn btn-outline-primary btn-sm">
                          Voir
                        </Link>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </>
  );
}
