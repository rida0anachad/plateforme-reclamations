import { reclamationApi } from '../../api/services.js';
import ListeReclamations from '../../components/ListeReclamations.jsx';

export default function AdminReclamations() {
  return (
    <ListeReclamations
      titre="Toutes les réclamations"
      sousTitre="Ouvrez une réclamation pour l'affecter à un responsable ou changer son statut."
      chargeur={reclamationApi.lister}
      montrerPersonnes
      messageVide="Aucune réclamation n'a encore été déposée."
    />
  );
}
