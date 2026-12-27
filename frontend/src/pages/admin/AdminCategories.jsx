import { useState } from 'react';
import { categorieApi } from '../../api/services.js';
import Chargement from '../../components/Chargement.jsx';
import MessageErreur from '../../components/MessageErreur.jsx';
import { useChargement } from '../../hooks/useChargement.js';

const FORMULAIRE_VIDE = { id: null, nom: '', description: '' };

export default function AdminCategories() {
  const { donnees: categories, erreur: erreurChargement, chargement, recharger } = useChargement(
    categorieApi.lister,
  );
  const [formulaire, setFormulaire] = useState(FORMULAIRE_VIDE);
  const [erreur, setErreur] = useState(null);
  const [succes, setSucces] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  const enEdition = formulaire.id !== null;

  function modifier(c) {
    setSucces(null);
    setErreur(null);
    setFormulaire({ id: c.id, nom: c.nom, description: c.description ?? '' });
  }

  function annuler() {
    setFormulaire(FORMULAIRE_VIDE);
    setErreur(null);
  }

  async function enregistrer(e) {
    e.preventDefault();
    setErreur(null);
    setSucces(null);
    setEnvoi(true);
    try {
      const nom = formulaire.nom.trim();
      if (enEdition) {
        await categorieApi.modifier(formulaire.id, nom, formulaire.description);
        setSucces('Catégorie modifiée.');
      } else {
        await categorieApi.creer(nom, formulaire.description);
        setSucces('Catégorie créée.');
      }
      setFormulaire(FORMULAIRE_VIDE);
      recharger();
    } catch (err) {
      setErreur(err);
    } finally {
      setEnvoi(false);
    }
  }

  async function supprimer(c) {
    if (!window.confirm(`Supprimer la catégorie « ${c.nom} » ?`)) return;
    setErreur(null);
    setSucces(null);
    try {
      await categorieApi.supprimer(c.id);
      setSucces('Catégorie supprimée.');
      if (formulaire.id === c.id) setFormulaire(FORMULAIRE_VIDE);
      recharger();
    } catch (err) {
      setErreur(err);
    }
  }

  return (
    <>
      <h1 className="h3 page-titre mb-4">Catégories</h1>
      {succes && (
        <div className="alert alert-success" role="status">
          {succes}
        </div>
      )}
      <MessageErreur erreur={erreur} />

      <div className="row g-4">
        <div className="col-lg-7">
          <div className="card">
            <div className="card-body">
              {chargement && !categories && <Chargement />}
              <MessageErreur erreur={erreurChargement} />
              {categories && (
                <div className="table-responsive">
                  <table className="table align-middle mb-0">
                    <thead>
                      <tr>
                        <th>N°</th>
                        <th>Nom</th>
                        <th>Description</th>
                        <th className="text-end">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {categories.map((c) => (
                        <tr key={c.id}>
                          <td>{c.id}</td>
                          <td className="fw-semibold">{c.nom}</td>
                          <td className="text-secondary">{c.description}</td>
                          <td className="text-end text-nowrap">
                            <button
                              type="button"
                              className="btn btn-outline-primary btn-sm me-2"
                              onClick={() => modifier(c)}
                            >
                              Modifier
                            </button>
                            <button
                              type="button"
                              className="btn btn-outline-danger btn-sm"
                              onClick={() => supprimer(c)}
                            >
                              Supprimer
                            </button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </div>
          </div>
        </div>

        <div className="col-lg-5">
          <div className="card">
            <div className="card-body">
              <h2 className="h5 mb-3">{enEdition ? `Modifier la catégorie n°${formulaire.id}` : 'Nouvelle catégorie'}</h2>
              <form onSubmit={enregistrer} noValidate>
                <div className="mb-3">
                  <label htmlFor="cat-nom" className="form-label">
                    Nom
                  </label>
                  <input
                    id="cat-nom"
                    className="form-control"
                    maxLength={100}
                    value={formulaire.nom}
                    onChange={(e) => setFormulaire({ ...formulaire, nom: e.target.value })}
                    required
                  />
                </div>
                <div className="mb-3">
                  <label htmlFor="cat-description" className="form-label">
                    Description <span className="text-secondary">(facultative)</span>
                  </label>
                  <textarea
                    id="cat-description"
                    rows={3}
                    className="form-control"
                    maxLength={255}
                    value={formulaire.description}
                    onChange={(e) => setFormulaire({ ...formulaire, description: e.target.value })}
                  />
                </div>
                <div className="d-flex gap-2">
                  <button type="submit" className="btn btn-primary" disabled={envoi}>
                    {enEdition ? 'Enregistrer' : 'Créer'}
                  </button>
                  {enEdition && (
                    <button type="button" className="btn btn-outline-secondary" onClick={annuler}>
                      Annuler
                    </button>
                  )}
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
