package com.secdesk.categorie_service.exception;

public class CategorieDejaExistanteException extends RuntimeException {

    public CategorieDejaExistanteException(String nom) {
        super("Une catégorie portant ce nom existe déjà : " + nom);
    }
}