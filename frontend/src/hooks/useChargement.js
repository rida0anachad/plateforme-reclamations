import { useCallback, useEffect, useState } from 'react';

// Charge des données au montage et à chaque changement de `deps`.
// `recharger()` relance le chargement (les anciennes données restent affichées pendant ce temps).
export function useChargement(chargeur, deps = []) {
  const [etat, setEtat] = useState({ donnees: null, erreur: null, chargement: true });
  const [compteur, setCompteur] = useState(0);

  useEffect(() => {
    let annule = false;
    setEtat((e) => ({ ...e, chargement: true, erreur: null }));
    chargeur().then(
      (donnees) => {
        if (!annule) setEtat({ donnees, erreur: null, chargement: false });
      },
      (erreur) => {
        if (!annule) setEtat({ donnees: null, erreur, chargement: false });
      },
    );
    return () => {
      annule = true;
    };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, compteur]);

  const recharger = useCallback(() => setCompteur((c) => c + 1), []);
  return { ...etat, recharger };
}
