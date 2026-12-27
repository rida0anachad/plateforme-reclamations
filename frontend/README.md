# SecDesk : interface web (frontend)

Interface React de la **plateforme de gestion des réclamations de sécurité informatique**.
Elle ne parle qu'à la **Gateway** (`http://localhost:8080`), jamais directement aux microservices.

## Prérequis
- Node.js 20.19 ou plus récent (testé avec Node 22) et npm
- Le back-end démarré : MySQL, `eureka-server`, `api-gateway`, `auth-service`, `categorie-service`, `reclamation-service`

## Installation et lancement (PowerShell)
```powershell
cd C:\projets\plateforme-reclamations\frontend
npm install
npm run dev
```
Ouvrir **http://localhost:5173** (et non `127.0.0.1` : le CORS de la Gateway n'autorise que `http://localhost:5173`).

Le port **5173 est fixe** (`strictPort`) : s'il est déjà utilisé, Vite refuse de démarrer au lieu de passer à
5174, ce qui ferait refuser toutes les requêtes par la Gateway.

Version de production : `npm run build` (le résultat est dans `dist/`).

## Configuration
L'adresse de la Gateway se règle dans `src/config.js` ou avec un fichier `.env` (voir `.env.example`) :
```
VITE_API_URL=http://localhost:8080
```

## Pages et rôles
| Rôle | Pages |
|---|---|
| Public | `/login`, `/register` |
| UTILISATEUR (et ADMIN) | `/reclamations` (mes réclamations), `/reclamations/nouvelle`, `/reclamations/:id` (détail + historique) |
| RESPONSABLE | `/traitement` (réclamations affectées), détail avec changement de statut |
| ADMIN | `/admin/reclamations` (toutes + affectation), `/admin/categories`, `/admin/comptes` |

## Structure du code (visite guidée)
```
src/
├── main.jsx                 point d'entrée : styles, routeur, fournisseur d'authentification
├── App.jsx                  table des routes, protégées par rôle
├── config.js                adresse de la Gateway, clé de session
├── api/
│   ├── client.js            fetch centralisé : en-tête Bearer, lecture des erreurs {status, erreur, details},
│   │                        déconnexion automatique sur 401
│   └── services.js          un appel par endpoint de l'API (auth, catégories, réclamations)
├── auth/
│   ├── AuthContext.jsx      connexion, déconnexion, session (sessionStorage), message d'expiration
│   └── roles.js             libellés et page d'accueil par rôle
├── hooks/useChargement.js   chargement de données (état, erreur, rechargement)
├── components/              Layout (menu latéral par rôle), RouteProtegee, ListeReclamations,
│                            StatutBadge, Timeline (historique), MessageErreur, Chargement
├── pages/                   Login, Register, MesReclamations, NouvelleReclamation, DetailReclamation,
│                            Traitement, NonTrouve
│   └── admin/               AdminReclamations, AdminCategories, AdminComptes
├── utils/                   statuts (libellés, transitions), format (dates)
└── styles/theme.css         thème (palette inspirée de PlainAdmin)
```

## Sécurité côté client (à citer dans le rapport)
- **Le serveur décide de tout.** Le rôle lu à la connexion sert uniquement à **afficher** les bons menus ; la
  Gateway (JWT) et les services refusent de toute façon une action non autorisée.
- **Jeton dans `sessionStorage`** (effacé à la fermeture de l'onglet). Compromis : `localStorage` persiste mais
  reste lisible par un script injecté (XSS) ; un cookie `HttpOnly` serait plus sûr mais demande des changements
  côté serveur.
- **Pas d'injection de HTML** : React échappe tout texte affiché ; `dangerouslySetInnerHTML` n'est jamais utilisé
  (testé avec une description contenant `<b>`).
- **Session expirée** : une réponse 401 efface la session et renvoie vers `/login` avec un message.
- **Déconnexion volontaire** : la page quittée n'est pas mémorisée (le prochain utilisateur peut avoir un autre rôle).
- **Aucune ressource externe** : ni police, ni script, ni CDN ; icônes et styles installés en local par npm.
- **Peu de dépendances** : `react`, `react-dom`, `react-router-dom`, `bootstrap` (CSS seulement), `bootstrap-icons`.
  Le JavaScript de Bootstrap n'est pas utilisé. `npm audit` : 0 vulnérabilité lors de la construction.

## Dépannage
| Symptôme | Cause probable |
|---|---|
| « Impossible de joindre le serveur » | La Gateway (port 8080) n'est pas démarrée, ou MySQL/Eureka manquent |
| Erreur CORS dans la console du navigateur | Page ouverte sur `127.0.0.1` ou sur un autre port que `http://localhost:5173` |
| `Port 5173 is already in use` | Une autre instance de `npm run dev` tourne : l'arrêter |
| Retour à `/login` après quelques minutes | Le jeton dure 1 heure : se reconnecter |
| 503 « Service temporairement indisponible » | `categorie-service` ou `auth-service` est arrêté |

## Inspiration et licences
Allure inspirée du template **PlainAdmin** (licence MIT). Aucun fichier, aucune image ni aucune police du template
n'est repris ; le style est écrit pour ce projet.
