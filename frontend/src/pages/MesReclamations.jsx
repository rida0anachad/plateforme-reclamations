import { Link } from 'react-router-dom';
import { reclamationApi } from '../api/services.js';
import ListeReclamations from '../components/ListeReclamations.jsx';

export default function MesReclamations() {
  return (
    <ListeReclamations
      titre="Mes réclamations"
      sousTitre="Suivez le traitement de vos signalements."
      chargeur={reclamationApi.mes}
      messageVide="Vous n'avez pas encore déposé de réclamation."
      actions={
        <Link to="/reclamations/nouvelle" className="btn btn-primary">
          <i className="bi bi-plus-circle" aria-hidden="true" /> Nouvelle réclamation
        </Link>
      }
    />
  );
}
