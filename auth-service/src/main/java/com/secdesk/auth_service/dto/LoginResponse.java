package com.secdesk.auth_service.dto;

public record LoginResponse(
        String token,
        String type,
        long expiresInSeconds,
        UtilisateurResponse utilisateur
) {
}