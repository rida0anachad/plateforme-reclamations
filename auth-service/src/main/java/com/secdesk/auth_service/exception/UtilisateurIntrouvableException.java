package com.secdesk.auth_service.exception;

public class UtilisateurIntrouvableException extends RuntimeException {

    public UtilisateurIntrouvableException(Long id) {
        super("Utilisateur introuvable : " + id);
    }
}