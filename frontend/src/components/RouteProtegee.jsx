import { Navigate, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';

function AccesInterdit() {
  return (
    <div className="card">
      <div className="card-body text-center py-5">
        <i className="bi bi-shield-lock display-4 text-danger" aria-hidden="true" />
        <h1 className="h4 mt-3">Accès interdit</h1>
        <p className="text-secondary mb-0">Votre rôle ne permet pas d'accéder à cette page.</p>
      </div>
    </div>
  );
}

// Redirige vers /login si non connecté ; affiche « accès interdit » si le rôle ne convient pas.
// (Ce contrôle améliore l'affichage ; la vraie sécurité est côté serveur.)
export default function RouteProtegee({ roles }) {
  const { estConnecte, role, deconnexionVolontaire } = useAuth();
  const location = useLocation();

  if (!estConnecte) {
    // On mémorise la page demandée pour y revenir après la connexion,
    // sauf après une déconnexion volontaire (le prochain utilisateur peut avoir un autre rôle).
    const etat = deconnexionVolontaire ? null : { depuis: location.pathname };
    return <Navigate to="/login" replace state={etat} />;
  }
  if (roles && !roles.includes(role)) {
    return <AccesInterdit />;
  }
  return <Outlet />;
}
