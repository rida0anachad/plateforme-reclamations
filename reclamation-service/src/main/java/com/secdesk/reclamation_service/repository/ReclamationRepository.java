package com.secdesk.reclamation_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.secdesk.reclamation_service.entity.Reclamation;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    List<Reclamation> findAllByOrderByDateCreationDesc();

    List<Reclamation> findByUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    List<Reclamation> findByResponsableIdOrderByDateCreationDesc(Long responsableId);
}