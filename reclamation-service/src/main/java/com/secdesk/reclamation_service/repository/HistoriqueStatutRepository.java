package com.secdesk.reclamation_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.secdesk.reclamation_service.entity.HistoriqueStatut;

public interface HistoriqueStatutRepository extends JpaRepository<HistoriqueStatut, Long> {

    List<HistoriqueStatut> findByReclamationIdOrderByDateChangementAscIdAsc(Long reclamationId);
}