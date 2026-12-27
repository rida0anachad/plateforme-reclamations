package com.secdesk.auth_service.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.secdesk.auth_service.dto.CreateUserRequest;
import com.secdesk.auth_service.dto.UtilisateurResponse;
import com.secdesk.auth_service.entity.Role;
import com.secdesk.auth_service.entity.Utilisateur;
import com.secdesk.auth_service.exception.EmailDejaUtiliseException;
import com.secdesk.auth_service.exception.OperationInterditeException;
import com.secdesk.auth_service.exception.UtilisateurIntrouvableException;
import com.secdesk.auth_service.repository.UtilisateurRepository;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UtilisateurResponse> lister() {
        return utilisateurRepository.findAll().stream().map(UtilisateurResponse::from).toList();
    }

    public List<UtilisateurResponse> listerResponsables() {
        return utilisateurRepository.findByRole(Role.RESPONSABLE).stream()
                .map(UtilisateurResponse::from).toList();
    }

    public UtilisateurResponse trouver(Long id) {
        return UtilisateurResponse.from(chercher(id));
    }

    public UtilisateurResponse creer(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (utilisateurRepository.existsByEmail(email)) {
            throw new EmailDejaUtiliseException(email);
        }
        Utilisateur utilisateur = new Utilisateur(
                request.nom().trim(),
                email,
                passwordEncoder.encode(request.motDePasse()),
                request.role()
        );
        return UtilisateurResponse.from(utilisateurRepository.save(utilisateur));
    }

    public UtilisateurResponse changerRole(Long id, Role nouveauRole, Long acteurId) {
        if (id.equals(acteurId)) {
            throw new OperationInterditeException("Un administrateur ne peut pas modifier son propre rôle");
        }
        Utilisateur utilisateur = chercher(id);
        utilisateur.setRole(nouveauRole);
        return UtilisateurResponse.from(utilisateurRepository.save(utilisateur));
    }

    public void supprimer(Long id, Long acteurId) {
        if (id.equals(acteurId)) {
            throw new OperationInterditeException("Un administrateur ne peut pas supprimer son propre compte");
        }
        utilisateurRepository.delete(chercher(id));
    }

    private Utilisateur chercher(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException(id));
    }
}