package com.secdesk.reclamation_service.exception;

public class AccesInterditException extends RuntimeException {

    public AccesInterditException() {
        super("Accès interdit : droits insuffisants");
    }

    public AccesInterditException(String message) {
        super(message);
    }
}