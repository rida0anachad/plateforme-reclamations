export const STATUTS = ['EN_ATTENTE', 'AFFECTEE', 'EN_COURS', 'RESOLUE', 'REJETEE'];

export const LIBELLES_STATUTS = {
  EN_ATTENTE: 'En attente',
  AFFECTEE: 'Affectée',
  EN_COURS: 'En cours',
  RESOLUE: 'Résolue',
  REJETEE: 'Rejetée',
};

// Miroir du diagramme d'états côté serveur. Sert UNIQUEMENT à proposer les bons boutons :
// c'est le serveur (reclamation-service) qui refuse toute transition interdite.
export const TRANSITIONS = {
  EN_ATTENTE: ['AFFECTEE', 'REJETEE'],
  AFFECTEE: ['EN_COURS', 'REJETEE'],
  EN_COURS: ['RESOLUE', 'REJETEE'],
  RESOLUE: [],
  REJETEE: [],
};
