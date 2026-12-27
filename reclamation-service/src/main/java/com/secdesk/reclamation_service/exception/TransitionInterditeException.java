package com.secdesk.reclamation_service.exception;

import com.secdesk.reclamation_service.entity.Statut;

public class TransitionInterditeException extends RuntimeException {

    public TransitionInterditeException(Statut depuis, Statut vers) {
        super(message(depuis, vers));
    }

    private static String message(Statut depuis, Statut vers) {
        String base = "Transition interdite : " + depuis + " -> " + vers;
        if (depuis.estFinal()) {
            return base + " (le statut " + depuis + " est final)";
        }
        return base + " (transitions autorisées : " + depuis.transitionsAutorisees() + ")";
    }
}