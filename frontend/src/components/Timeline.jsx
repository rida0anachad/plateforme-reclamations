import { formaterDate } from '../utils/format.js';
import StatutBadge from './StatutBadge.jsx';

// Chronologie de l'historique d'audit : qui, quand, ancien -> nouveau statut, commentaire.
// Le contenu est affiché comme du texte (React l'échappe : pas d'injection de HTML).
export default function Timeline({ lignes, libelleActeur }) {
  return (
    <ol className="timeline">
      {lignes.map((l) => (
        <li key={l.id} className="timeline-item">
          <div className="d-flex flex-wrap align-items-center gap-2">
            {l.ancienStatut ? (
              <>
                <StatutBadge statut={l.ancienStatut} />
                <i className="bi bi-arrow-right text-secondary" aria-hidden="true" />
                <StatutBadge statut={l.nouveauStatut} />
              </>
            ) : (
              <>
                <span className="fw-semibold">Création</span>
                <StatutBadge statut={l.nouveauStatut} />
              </>
            )}
          </div>
          <div className="text-secondary small mt-1">
            {formaterDate(l.dateChangement)} · {libelleActeur(l.acteurId)}
          </div>
          {l.commentaire && <div className="mt-1">{l.commentaire}</div>}
        </li>
      ))}
    </ol>
  );
}
