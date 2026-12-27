import { requete } from './client.js';

const vide = (texte) => (texte && texte.trim() ? texte.trim() : undefined);

export const authApi = {
  login: (email, motDePasse) =>
    requete('/auth/login', { method: 'POST', corps: { email, motDePasse }, authentifie: false }),
  register: (nom, email, motDePasse) =>
    requete('/auth/register', { method: 'POST', corps: { nom, email, motDePasse }, authentifie: false }),
  utilisateurs: () => requete('/auth/users'),
  responsables: () => requete('/auth/users/responsables'),
  creerUtilisateur: (donnees) => requete('/auth/users', { method: 'POST', corps: donnees }),
  changerRole: (id, role) => requete(`/auth/users/${id}/role`, { method: 'PUT', corps: { role } }),
  supprimerUtilisateur: (id) => requete(`/auth/users/${id}`, { method: 'DELETE' }),
};

export const categorieApi = {
  lister: () => requete('/categories'),
  creer: (nom, description) =>
    requete('/categories', { method: 'POST', corps: { nom, description: vide(description) } }),
  modifier: (id, nom, description) =>
    requete(`/categories/${id}`, { method: 'PUT', corps: { nom, description: vide(description) } }),
  supprimer: (id) => requete(`/categories/${id}`, { method: 'DELETE' }),
};

export const reclamationApi = {
  mes: () => requete('/reclamations/mes'),
  lister: () => requete('/reclamations'),
  detail: (id) => requete(`/reclamations/${id}`),
  historique: (id) => requete(`/reclamations/${id}/historique`),
  deposer: (donnees) => requete('/reclamations', { method: 'POST', corps: donnees }),
  changerStatut: (id, nouveauStatut, commentaire) =>
    requete(`/reclamations/${id}/statut`, {
      method: 'PUT',
      corps: { nouveauStatut, commentaire: vide(commentaire) },
    }),
  affecter: (id, responsableId, commentaire) =>
    requete(`/reclamations/${id}/affectation`, {
      method: 'PUT',
      corps: { responsableId, commentaire: vide(commentaire) },
    }),
};
