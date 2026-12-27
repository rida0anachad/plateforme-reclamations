package com.secdesk.reclamation_service.dto;

import com.secdesk.reclamation_service.entity.Statut;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangementStatutRequest(

        @NotNull(message = "Le nouveau statut est obligatoire")
        Statut nouveauStatut,

        @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
        String commentaire
) {
}