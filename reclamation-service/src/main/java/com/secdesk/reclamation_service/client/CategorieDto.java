package com.secdesk.reclamation_service.client;

// Réponse de categorie-service (GET /categories/{id}) : seuls les champs utiles
public record CategorieDto(Long id, String nom, String description) {
}