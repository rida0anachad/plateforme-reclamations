package com.secdesk.categorie_service.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.secdesk.categorie_service.dto.CategorieRequest;
import com.secdesk.categorie_service.dto.CategorieResponse;
import com.secdesk.categorie_service.entity.Categorie;
import com.secdesk.categorie_service.exception.CategorieDejaExistanteException;
import com.secdesk.categorie_service.exception.CategorieIntrouvableException;
import com.secdesk.categorie_service.repository.CategorieRepository;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;

    public CategorieService(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    public List<CategorieResponse> lister() {
        return categorieRepository.findAll(Sort.by("id")).stream()
                .map(CategorieResponse::from).toList();
    }

    public CategorieResponse trouver(Long id) {
        return CategorieResponse.from(chercher(id));
    }

    public CategorieResponse creer(CategorieRequest request) {
        String nom = request.nom().trim();
        if (categorieRepository.existsByNom(nom)) {
            throw new CategorieDejaExistanteException(nom);
        }
        Categorie categorie = new Categorie(nom, nettoyer(request.description()));
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    public CategorieResponse modifier(Long id, CategorieRequest request) {
        Categorie categorie = chercher(id);
        String nom = request.nom().trim();
        if (categorieRepository.existsByNomAndIdNot(nom, id)) {
            throw new CategorieDejaExistanteException(nom);
        }
        categorie.setNom(nom);
        categorie.setDescription(nettoyer(request.description()));
        return CategorieResponse.from(categorieRepository.save(categorie));
    }

    public void supprimer(Long id) {
        categorieRepository.delete(chercher(id));
    }

    private Categorie chercher(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new CategorieIntrouvableException(id));
    }

    // Description vide ou composée d'espaces : on stocke null
    private String nettoyer(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }
        return description.trim();
    }
}