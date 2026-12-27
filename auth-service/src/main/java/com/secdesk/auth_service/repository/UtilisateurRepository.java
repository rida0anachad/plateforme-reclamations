package com.secdesk.auth_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.secdesk.auth_service.entity.Role;
import com.secdesk.auth_service.entity.Utilisateur;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRole(Role role);

    List<Utilisateur> findByRole(Role role);
}