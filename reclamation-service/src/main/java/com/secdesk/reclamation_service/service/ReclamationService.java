package com.secdesk.reclamation_service.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.secdesk.reclamation_service.dto.AffectationRequest;
import com.secdesk.reclamation_service.dto.ChangementStatutRequest;
import com.secdesk.reclamation_service.dto.HistoriqueResponse;
import com.secdesk.reclamation_service.dto.ReclamationRequest;
import com.secdesk.reclamation_service.dto.ReclamationResponse;
import com.secdesk.reclamation_service.entity.Reclamation;
import com.secdesk.reclamation_service.entity.Statut;
import com.secdesk.reclamation_service.exception.AccesInterditException;
import com.secdesk.reclamation_service.exception.OperationInterditeException;
import com.secdesk.reclamation_service.exception.ReclamationIntrouvableException;
import com.secdesk.reclamation_service.exception.RequeteInvalideException;
import com.secdesk.reclamation_service.exception.TransitionInterditeException;
import com.secdesk.reclamation_service.repository.HistoriqueStatutRepository;
import com.secdesk.reclamation_service.repository.ReclamationRepository;

@Service
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final HistoriqueStatutRepository historiqueRepository;
    private final VerificationsExternes verificationsExternes;
    private final TransactionTemplate transactionTemplate;

    public ReclamationService(ReclamationRepository reclamationRepository,
                              HistoriqueStatutRepository historiqueRepository,
                              VerificationsExternes verificationsExternes,
                              PlatformTransactionManager transactionManager) {
        this.reclamationRepository = reclamationRepository;
        this.historiqueRepository = historiqueRepository;
        this.verificationsExternes = verificationsExternes;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    // Pas de @Transactional ici : l'appel réseau vers categorie-service ne doit pas garder une
    // connexion à la base ouverte. Le save() ouvre sa propre transaction, qui enregistre
    // la réclamation ET sa première ligne d'historique (cascade) de façon atomique.
    public ReclamationResponse deposer(Appelant appelant, ReclamationRequest request) {
        if (!appelant.estUtilisateur() && !appelant.estAdmin()) {
            throw new AccesInterditException(
                    "Seuls un utilisateur ou un administrateur peuvent déposer une réclamation");
        }

        // Vérification inter-services (OpenFeign) AVANT toute écriture
        verificationsExternes.verifierCategorie(request.categorieId());

        Reclamation reclamation = new Reclamation(
                request.titre().trim(),
                request.description().trim(),
                request.categorieId(),
                appelant.id()   // l'auteur vient de l'identité de l'appelant, jamais du corps de la requête
        );
        // Première ligne d'audit : création (pas d'ancien statut)
        reclamation.ajouterHistorique(null, Statut.EN_ATTENTE, appelant.id(), "Réclamation déposée");

        return ReclamationResponse.from(reclamationRepository.save(reclamation));
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> mesReclamations(Appelant appelant) {
        return reclamationRepository.findByUtilisateurIdOrderByDateCreationDesc(appelant.id())
                .stream().map(ReclamationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ReclamationResponse> lister(Appelant appelant) {
        List<Reclamation> reclamations;
        if (appelant.estAdmin()) {
            reclamations = reclamationRepository.findAllByOrderByDateCreationDesc();
        } else if (appelant.estResponsable()) {
            reclamations = reclamationRepository.findByResponsableIdOrderByDateCreationDesc(appelant.id());
        } else {
            throw new AccesInterditException(
                    "Liste réservée aux responsables et aux administrateurs (utilisez /reclamations/mes)");
        }
        return reclamations.stream().map(ReclamationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ReclamationResponse trouver(Appelant appelant, Long id) {
        Reclamation reclamation = chercher(id);
        verifierLecture(appelant, reclamation);
        return ReclamationResponse.from(reclamation);
    }

    // Affectation d'un responsable (ADMIN). Ordre : droits, réclamation, transition,
    // vérification inter-services (sans transaction ouverte), puis écriture atomique.
    public ReclamationResponse affecter(Appelant appelant, Long id, AffectationRequest request) {
        if (!appelant.estAdmin()) {
            throw new AccesInterditException("Seul un administrateur peut affecter un responsable");
        }

        // 1. Contrôles qui ne nécessitent aucun appel réseau
        Reclamation courante = chercher(id);
        if (!courante.getStatut().peutPasserA(Statut.AFFECTEE)) {
            throw new TransitionInterditeException(courante.getStatut(), Statut.AFFECTEE);
        }

        // 2. Vérification inter-services (OpenFeign) : le responsable existe et a le bon rôle
        verificationsExternes.verifierResponsable(request.responsableId());

        // 3. Écriture atomique : on relit la réclamation dans la transaction
        String commentaire = nettoyer(request.commentaire());
        return transactionTemplate.execute(status -> {
            Reclamation reclamation = chercher(id);
            Statut ancien = reclamation.getStatut();
            // Revérification : une autre requête a pu modifier la réclamation entre-temps
            if (!ancien.peutPasserA(Statut.AFFECTEE)) {
                throw new TransitionInterditeException(ancien, Statut.AFFECTEE);
            }
            reclamation.setResponsableId(request.responsableId());
            reclamation.setStatut(Statut.AFFECTEE);
            String motif = (commentaire != null)
                    ? commentaire
                    : "Affectation au responsable n°" + request.responsableId();
            reclamation.ajouterHistorique(ancien, Statut.AFFECTEE, appelant.id(), motif);
            return ReclamationResponse.from(reclamationRepository.save(reclamation));
        });
    }

    @Transactional
    public ReclamationResponse changerStatut(Appelant appelant, Long id, ChangementStatutRequest request) {
        Reclamation reclamation = chercher(id);
        verifierDroitStatut(appelant, reclamation);

        Statut ancien = reclamation.getStatut();
        Statut nouveau = request.nouveauStatut();

        // 1. La transition doit être autorisée par le diagramme d'états
        if (!ancien.peutPasserA(nouveau)) {
            throw new TransitionInterditeException(ancien, nouveau);
        }
        // 2. L'affectation passe par son propre endpoint (il faut un responsable)
        if (nouveau == Statut.AFFECTEE) {
            throw new OperationInterditeException(
                    "Le passage à AFFECTEE se fait par l'affectation d'un responsable "
                            + "(PUT /reclamations/{id}/affectation)");
        }
        // 3. Un rejet doit être justifié
        String commentaire = nettoyer(request.commentaire());
        if (nouveau == Statut.REJETEE && commentaire == null) {
            throw new RequeteInvalideException("Un commentaire est obligatoire pour rejeter une réclamation");
        }

        reclamation.setStatut(nouveau);
        reclamation.ajouterHistorique(ancien, nouveau, appelant.id(), commentaire);
        return ReclamationResponse.from(reclamationRepository.save(reclamation));
    }

    @Transactional(readOnly = true)
    public List<HistoriqueResponse> historique(Appelant appelant, Long id) {
        Reclamation reclamation = chercher(id);
        verifierLecture(appelant, reclamation);
        return historiqueRepository.findByReclamationIdOrderByDateChangementAscIdAsc(id)
                .stream().map(HistoriqueResponse::from).toList();
    }

    Reclamation chercher(Long id) {
        return reclamationRepository.findById(id)
                .orElseThrow(() -> new ReclamationIntrouvableException(id));
    }

    // Peut lire : un admin, l'auteur, ou le responsable affecté
    void verifierLecture(Appelant appelant, Reclamation reclamation) {
        boolean autorise = appelant.estAdmin()
                || appelant.id().equals(reclamation.getUtilisateurId())
                || (appelant.estResponsable() && appelant.id().equals(reclamation.getResponsableId()));
        if (!autorise) {
            throw new AccesInterditException("Vous n'avez pas accès à cette réclamation");
        }
    }

    // Peut changer le statut : un admin, ou le responsable affecté à cette réclamation
    private void verifierDroitStatut(Appelant appelant, Reclamation reclamation) {
        boolean autorise = appelant.estAdmin()
                || (appelant.estResponsable() && appelant.id().equals(reclamation.getResponsableId()));
        if (!autorise) {
            throw new AccesInterditException(
                    "Seuls l'administrateur ou le responsable affecté peuvent modifier le statut");
        }
    }

    // Commentaire vide ou composé d'espaces : on stocke null
    private String nettoyer(String texte) {
        if (texte == null || texte.isBlank()) {
            return null;
        }
        return texte.trim();
    }
}