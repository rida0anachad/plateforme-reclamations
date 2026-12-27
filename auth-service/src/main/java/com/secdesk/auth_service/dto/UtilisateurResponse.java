package com.secdesk.auth_service.dto;

import com.secdesk.auth_service.entity.Role;
import com.secdesk.auth_service.entity.Utilisateur;

public record UtilisateurResponse(Long id, String nom, String email, Role role) {

    public static UtilisateurResponse from(Utilisateur u) {
        return new UtilisateurResponse(u.getId(), u.getNom(), u.getEmail(), u.getRole());
    }
}