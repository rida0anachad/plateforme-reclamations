import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext.jsx';
import { pageAccueil } from './auth/roles.js';
import Layout from './components/Layout.jsx';
import RouteProtegee from './components/RouteProtegee.jsx';
import AdminCategories from './pages/admin/AdminCategories.jsx';
import AdminComptes from './pages/admin/AdminComptes.jsx';
import AdminReclamations from './pages/admin/AdminReclamations.jsx';
import DetailReclamation from './pages/DetailReclamation.jsx';
import Login from './pages/Login.jsx';
import MesReclamations from './pages/MesReclamations.jsx';
import NonTrouve from './pages/NonTrouve.jsx';
import NouvelleReclamation from './pages/NouvelleReclamation.jsx';
import Register from './pages/Register.jsx';
import Traitement from './pages/Traitement.jsx';

function Accueil() {
  const { role } = useAuth();
  return <Navigate to={pageAccueil(role)} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Tout ce qui suit exige d'être connecté */}
      <Route element={<RouteProtegee />}>
        <Route element={<Layout />}>
          <Route index element={<Accueil />} />

          {/* Utilisateur (l'administrateur peut aussi déposer) */}
          <Route element={<RouteProtegee roles={['UTILISATEUR', 'ADMIN']} />}>
            <Route path="reclamations" element={<MesReclamations />} />
            <Route path="reclamations/nouvelle" element={<NouvelleReclamation />} />
          </Route>

          {/* Détail : tous les rôles (le serveur décide qui a le droit de voir quoi) */}
          <Route path="reclamations/:id" element={<DetailReclamation />} />

          <Route element={<RouteProtegee roles={['RESPONSABLE']} />}>
            <Route path="traitement" element={<Traitement />} />
          </Route>

          <Route element={<RouteProtegee roles={['ADMIN']} />}>
            <Route path="admin/reclamations" element={<AdminReclamations />} />
            <Route path="admin/categories" element={<AdminCategories />} />
            <Route path="admin/comptes" element={<AdminComptes />} />
          </Route>

          <Route path="*" element={<NonTrouve />} />
        </Route>
      </Route>

      <Route path="*" element={<Navigate to="/login" replace />} />
    </Routes>
  );
}
