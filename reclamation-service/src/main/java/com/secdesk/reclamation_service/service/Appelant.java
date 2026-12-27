package com.secdesk.reclamation_service.service;

// Identité de l'appelant : fournie par la Gateway (X-User-Id, X-User-Role) à partir du JWT
public record Appelant(Long id, String role) {

    public boolean estAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean estResponsable() {
        return "RESPONSABLE".equals(role);
    }

    public boolean estUtilisateur() {
        return "UTILISATEUR".equals(role);
    }
}