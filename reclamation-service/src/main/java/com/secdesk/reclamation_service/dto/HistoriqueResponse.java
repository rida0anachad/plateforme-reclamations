package com.secdesk.reclamation_service.dto;

import java.time.LocalDateTime;

import com.secdesk.reclamation_service.entity.HistoriqueStatut;
import com.secdesk.reclamation_service.entity.Statut;

public record HistoriqueResponse(
        Long id,
        Statut ancienStatut,
        Statut nouveauStatut,
        Long acteurId,
        String commentaire,
        LocalDateTime dateChangement
) {

    public static HistoriqueResponse from(HistoriqueStatut h) {
        return new HistoriqueResponse(
                h.getId(),
                h.getAncienStatut(),
                h.getNouveauStatut(),
                h.getActeurId(),
                h.getCommentaire(),
                h.getDateChangement()
        );
    }
}