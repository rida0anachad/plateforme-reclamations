package com.secdesk.reclamation_service.client;

// Réponse d'auth-service (GET /auth/internal/users/{id}) : le rôle est lu comme texte
public record UtilisateurDto(Long id, String nom, String email, String role) {
}