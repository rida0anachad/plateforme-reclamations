package com.secdesk.categorie_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.secdesk.categorie_service.entity.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByNom(String nom);

    boolean existsByNomAndIdNot(String nom, Long id);
}