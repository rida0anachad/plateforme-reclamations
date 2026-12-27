import { reclamationApi } from '../api/services.js';
import ListeReclamations from '../components/ListeReclamations.jsx';

export default function Traitement() {
  return (
    <ListeReclamations
      titre="Réclamations affectées"
      sousTitre="Les réclamations dont vous êtes responsable. Ouvrez-en une pour changer son statut."
      chargeur={reclamationApi.lister}
      montrerPersonnes
      messageVide="Aucune réclamation ne vous est affectée pour le moment."
    />
  );
}
