package com.secdesk.reclamation_service.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "reclamation")
public class Reclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut;

    // Liens par identifiant vers les autres services (pas de clé étrangère entre bases)
    @Column(nullable = false)
    private Long categorieId;

    @Column(nullable = false)
    private Long utilisateurId;

    @Column
    private Long responsableId;

    @OneToMany(mappedBy = "reclamation", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateChangement ASC, id ASC")
    private List<HistoriqueStatut> historique = new ArrayList<>();

    public Reclamation() {
    }

    public Reclamation(String titre, String description, Long categorieId, Long utilisateurId) {
        this.titre = titre;
        this.description = description;
        this.categorieId = categorieId;
        this.utilisateurId = utilisateurId;
        this.statut = Statut.EN_ATTENTE;
        this.dateCreation = LocalDateTime.now();
    }

    // Ajoute une ligne d'audit ; elle sera enregistrée avec la réclamation (cascade)
    public void ajouterHistorique(Statut ancienStatut, Statut nouveauStatut,
                                  Long acteurId, String commentaire) {
        this.historique.add(new HistoriqueStatut(this, ancienStatut, nouveauStatut,
                acteurId, commentaire));
    }

    public Long getId() { return id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateCreation() { return dateCreation; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public Long getCategorieId() { return categorieId; }
    public void setCategorieId(Long categorieId) { this.categorieId = categorieId; }

    public Long getUtilisateurId() { return utilisateurId; }

    public Long getResponsableId() { return responsableId; }
    public void setResponsableId(Long responsableId) { this.responsableId = responsableId; }

    public List<HistoriqueStatut> getHistorique() { return historique; }
}