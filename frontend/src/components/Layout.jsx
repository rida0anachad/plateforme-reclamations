import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext.jsx';
import { LIBELLES_ROLES } from '../auth/roles.js';

const MENUS = {
  UTILISATEUR: [
    { section: 'Réclamations' },
    { to: '/reclamations', icone: 'bi-inbox', texte: 'Mes réclamations', end: true },
    { to: '/reclamations/nouvelle', icone: 'bi-plus-circle', texte: 'Nouvelle réclamation' },
  ],
  RESPONSABLE: [
    { section: 'Traitement' },
    { to: '/traitement', icone: 'bi-clipboard-check', texte: 'Réclamations affectées' },
  ],
  ADMIN: [
    { section: 'Administration' },
    { to: '/admin/reclamations', icone: 'bi-list-check', texte: 'Toutes les réclamations' },
    { to: '/admin/categories', icone: 'bi-tags', texte: 'Catégories' },
    { to: '/admin/comptes', icone: 'bi-people', texte: 'Comptes' },
    { section: 'Mes demandes' },
    { to: '/reclamations', icone: 'bi-inbox', texte: 'Mes réclamations', end: true },
    { to: '/reclamations/nouvelle', icone: 'bi-plus-circle', texte: 'Nouvelle réclamation' },
  ],
};

export default function Layout() {
  const { utilisateur, role, deconnecter } = useAuth();
  const [ouvert, setOuvert] = useState(false);
  const location = useLocation();

  useEffect(() => {
    setOuvert(false);
  }, [location.pathname]);

  const menu = MENUS[role] ?? [];

  return (
    <div className="app">
      <aside className={`sidebar ${ouvert ? 'ouvert' : ''}`} aria-label="Navigation principale">
        <div className="brand">
          <i className="bi bi-shield-lock-fill" aria-hidden="true" />
          <span>SecDesk</span>
        </div>
        <nav className="nav flex-column gap-1">
          {menu.map((item, i) =>
            item.section ? (
              <div key={i} className="sidebar-section">
                {item.section}
              </div>
            ) : (
              <NavLink key={item.to} to={item.to} end={item.end} className="nav-link">
                <i className={`bi ${item.icone}`} aria-hidden="true" />
                {item.texte}
              </NavLink>
            ),
          )}
        </nav>
      </aside>
      {ouvert && <div className="voile" onClick={() => setOuvert(false)} aria-hidden="true" />}

      <div className="contenu">
        <header className="topbar d-flex align-items-center justify-content-between px-3 px-lg-4 py-3">
          <button
            type="button"
            className="btn btn-primary d-lg-none"
            onClick={() => setOuvert((o) => !o)}
            aria-label="Ouvrir le menu"
          >
            <i className="bi bi-list" aria-hidden="true" /> Menu
          </button>
          <div className="d-none d-lg-block text-secondary small">
            Plateforme de gestion des réclamations de sécurité informatique
          </div>
          <div className="d-flex align-items-center gap-3">
            <div className="text-end lh-sm">
              <div className="fw-semibold">{utilisateur?.nom}</div>
              <div className="small text-secondary">{LIBELLES_ROLES[role] ?? role}</div>
            </div>
            <button type="button" className="btn btn-outline-secondary btn-sm" onClick={deconnecter}>
              <i className="bi bi-box-arrow-right" aria-hidden="true" /> Déconnexion
            </button>
          </div>
        </header>
        <main className="p-3 p-lg-4">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
