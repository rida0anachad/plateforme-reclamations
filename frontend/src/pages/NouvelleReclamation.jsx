import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { categorieApi, reclamationApi } from '../api/services.js';
import Chargement from '../components/Chargement.jsx';
import MessageErreur from '../components/MessageErreur.jsx';
import { useChargement } from '../hooks/useChargement.js';

export default function NouvelleReclamation() {
  const navigate = useNavigate();
  const { donnees: categories, erreur: erreurCategories, chargement } = useChargement(categorieApi.lister);
  const [titre, setTitre] = useState('');
  const [description, setDescription] = useState('');
  const [categorieId, setCategorieId] = useState('');
  const [erreur, setErreur] = useState(null);
  const [envoi, setEnvoi] = useState(false);

  async function soumettre(e) {
    e.preventDefault();
    setErreur(null);
    setEnvoi(true);
    try {
      const creee = await reclamationApi.deposer({
        titre: titre.trim(),
        description: description.trim(),
        categorieId: categorieId ? Number(categorieId) : null,
      });
      navigate(`/reclamations/${creee.id}`, { replace: true });
    } catch (err) {
      setErreur(err);
      setEnvoi(false);
    }
  }

  return (
    <>
      <h1 className="h3 page-titre mb-4">Nouvelle réclamation</h1>
      <div className="card">
        <div className="card-body p-4">
          {chargement && !categories && <Chargement />}
          <MessageErreur erreur={erreurCategories} />
          <MessageErreur erreur={erreur} />

          {categories && (
            <form onSubmit={soumettre} noValidate>
              <div className="mb-3">
                <label htmlFor="titre" className="form-label">
                  Titre
                </label>
                <input
                  id="titre"
                  className="form-control"
                  maxLength={200}
                  placeholder="Ex. : Email de phishing reçu"
                  value={titre}
                  onChange={(e) => setTitre(e.target.value)}
                  required
                />
              </div>
              <div className="mb-3">
                <label htmlFor="categorie" className="form-label">
                  Catégorie
                </label>
                <select
                  id="categorie"
                  className="form-select"
                  value={categorieId}
                  onChange={(e) => setCategorieId(e.target.value)}
                  required
                >
                  <option value="">Choisir une catégorie...</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>
                      {c.nom}
                    </option>
                  ))}
                </select>
                {categorieId && (
                  <div className="form-text">
                    {categories.find((c) => String(c.id) === categorieId)?.description}
                  </div>
                )}
              </div>
              <div className="mb-4">
                <label htmlFor="description" className="form-label">
                  Description
                </label>
                <textarea
                  id="description"
                  rows={6}
                  className="form-control"
                  maxLength={2000}
                  placeholder="Décrivez précisément ce que vous avez observé."
                  value={description}
                  onChange={(e) => setDescription(e.target.value)}
                  required
                />
                <div className="form-text text-end">{description.length} / 2000</div>
              </div>
              <div className="d-flex gap-2">
                <button type="submit" className="btn btn-primary" disabled={envoi}>
                  {envoi ? 'Envoi...' : 'Déposer la réclamation'}
                </button>
                <Link to="/reclamations" className="btn btn-outline-secondary">
                  Annuler
                </Link>
              </div>
            </form>
          )}
        </div>
      </div>
    </>
  );
}
