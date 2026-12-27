export const LIBELLES_ROLES = {
  UTILISATEUR: 'Utilisateur',
  RESPONSABLE: 'Responsable',
  ADMIN: 'Administrateur',
};

export const ROLES = ['UTILISATEUR', 'RESPONSABLE', 'ADMIN'];

// Page d'accueil après connexion, selon le rôle
export function pageAccueil(role) {
  switch (role) {
    case 'ADMIN':
      return '/admin/reclamations';
    case 'RESPONSABLE':
      return '/traitement';
    default:
      return '/reclamations';
  }
}
