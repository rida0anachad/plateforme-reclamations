package com.secdesk.categorie_service.exception;

public class CategorieIntrouvableException extends RuntimeException {

    public CategorieIntrouvableException(Long id) {
        super("Catégorie introuvable : " + id);
    }
}