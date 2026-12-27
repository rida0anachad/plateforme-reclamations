package com.secdesk.reclamation_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AffectationRequest(

        @NotNull(message = "Le responsable est obligatoire")
        @Positive(message = "L'identifiant du responsable doit être positif")
        Long responsableId,

        @Size(max = 1000, message = "Le commentaire ne doit pas dépasser 1000 caractères")
        String commentaire
) {
}