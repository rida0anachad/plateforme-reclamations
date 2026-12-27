package com.secdesk.reclamation_service.exception;

public class ReclamationIntrouvableException extends RuntimeException {

    public ReclamationIntrouvableException(Long id) {
        super("Réclamation introuvable : " + id);
    }
}