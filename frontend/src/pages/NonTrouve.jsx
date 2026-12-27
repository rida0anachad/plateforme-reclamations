import { Link } from 'react-router-dom';

export default function NonTrouve() {
  return (
    <div className="card">
      <div className="card-body text-center py-5">
        <i className="bi bi-compass display-4 text-secondary" aria-hidden="true" />
        <h1 className="h4 mt-3">Page introuvable</h1>
        <Link to="/" className="btn btn-primary mt-2">
          Retour à l'accueil
        </Link>
      </div>
    </div>
  );
}
