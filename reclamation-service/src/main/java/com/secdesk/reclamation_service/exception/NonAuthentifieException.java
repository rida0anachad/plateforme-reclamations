package com.secdesk.reclamation_service.exception;

public class NonAuthentifieException extends RuntimeException {

    public NonAuthentifieException() {
        super("Authentification requise");
    }
}