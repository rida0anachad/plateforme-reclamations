package com.secdesk.categorie_service.dto;

import com.secdesk.categorie_service.entity.Categorie;

public record CategorieResponse(Long id, String nom, String description) {

    public static CategorieResponse from(Categorie c) {
        return new CategorieResponse(c.getId(), c.getNom(), c.getDescription());
    }
}