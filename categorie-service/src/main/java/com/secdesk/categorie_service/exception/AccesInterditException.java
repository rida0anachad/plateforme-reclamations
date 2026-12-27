package com.secdesk.categorie_service.exception;

public class AccesInterditException extends RuntimeException {

    public AccesInterditException() {
        super("Accès interdit : droits insuffisants");
    }
}