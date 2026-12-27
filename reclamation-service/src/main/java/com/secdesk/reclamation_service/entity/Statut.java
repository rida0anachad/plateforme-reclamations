package com.secdesk.reclamation_service.entity;

import java.util.EnumSet;
import java.util.Set;

/**
 * Statuts d'une réclamation et table des transitions autorisées.
 * Une réclamation ne peut évoluer que selon ce graphe ; RESOLUE et REJETEE sont finaux.
 */
public enum Statut {
    EN_ATTENTE,
    AFFECTEE,
    EN_COURS,
    RESOLUE,
    REJETEE;

    /** Statuts vers lesquels on peut passer depuis le statut courant. */
    public Set<Statut> transitionsAutorisees() {
        return switch (this) {
            case EN_ATTENTE -> EnumSet.of(AFFECTEE, REJETEE);
            case AFFECTEE -> EnumSet.of(EN_COURS, REJETEE);
            case EN_COURS -> EnumSet.of(RESOLUE, REJETEE);
            case RESOLUE, REJETEE -> EnumSet.noneOf(Statut.class);
        };
    }

    /** Vrai si le passage vers la cible est autorisé (une cible nulle est toujours refusée). */
    public boolean peutPasserA(Statut cible) {
        return cible != null && transitionsAutorisees().contains(cible);
    }

    /** Vrai si le statut est final (aucune transition possible). */
    public boolean estFinal() {
        return transitionsAutorisees().isEmpty();
    }
}