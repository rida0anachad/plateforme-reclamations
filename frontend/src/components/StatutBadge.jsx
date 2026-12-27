import { LIBELLES_STATUTS } from '../utils/statuts.js';

export default function StatutBadge({ statut }) {
  return <span className={`badge badge-statut statut-${statut}`}>{LIBELLES_STATUTS[statut] ?? statut}</span>;
}
