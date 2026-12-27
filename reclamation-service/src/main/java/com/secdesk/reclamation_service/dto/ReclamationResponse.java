package com.secdesk.reclamation_service.dto;

import java.time.LocalDateTime;

import com.secdesk.reclamation_service.entity.Reclamation;
import com.secdesk.reclamation_service.entity.Statut;

public record ReclamationResponse(
        Long id,
        String titre,
        String description,
        LocalDateTime dateCreation,
        Statut statut,
        Long categorieId,
        Long utilisateurId,
        Long responsableId
) {

    public static ReclamationResponse from(Reclamation r) {
        return new ReclamationResponse(
                r.getId(),
                r.getTitre(),
                r.getDescription(),
                r.getDateCreation(),
                r.getStatut(),
                r.getCategorieId(),
                r.getUtilisateurId(),
                r.getResponsableId()
        );
    }
}