package com.secdesk.reclamation_service.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "historique_statut")
public class HistoriqueStatut {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reclamation_id", nullable = false)
    private Reclamation reclamation;

    // Nul pour la première ligne (création de la réclamation)
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Statut ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut nouveauStatut;

    // Id de l'utilisateur qui a agi (vient du JWT, jamais du client)
    @Column(nullable = false)
    private Long acteurId;

    @Column(length = 1000)
    private String commentaire;

    @Column(nullable = false)
    private LocalDateTime dateChangement;

    public HistoriqueStatut() {
    }

    public HistoriqueStatut(Reclamation reclamation, Statut ancienStatut, Statut nouveauStatut,
                            Long acteurId, String commentaire) {
        this.reclamation = reclamation;
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.acteurId = acteurId;
        this.commentaire = commentaire;
        this.dateChangement = LocalDateTime.now();
    }

    // Pas de setters : l'historique est un journal d'audit, il ne se modifie pas
    public Long getId() { return id; }
    public Reclamation getReclamation() { return reclamation; }
    public Statut getAncienStatut() { return ancienStatut; }
    public Statut getNouveauStatut() { return nouveauStatut; }
    public Long getActeurId() { return acteurId; }
    public String getCommentaire() { return commentaire; }
    public LocalDateTime getDateChangement() { return dateChangement; }
}