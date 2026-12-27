package com.secdesk.auth_service.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.secdesk.auth_service.dto.LoginRequest;
import com.secdesk.auth_service.dto.LoginResponse;
import com.secdesk.auth_service.dto.RegisterRequest;
import com.secdesk.auth_service.dto.UtilisateurResponse;
import com.secdesk.auth_service.entity.Role;
import com.secdesk.auth_service.entity.Utilisateur;
import com.secdesk.auth_service.exception.EmailDejaUtiliseException;
import com.secdesk.auth_service.exception.IdentifiantsInvalidesException;
import com.secdesk.auth_service.repository.UtilisateurRepository;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Faux hash comparé quand l'email n'existe pas : temps de réponse constant
    private final String hashFactice;

    public AuthService(UtilisateurRepository utilisateurRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFactice = passwordEncoder.encode("mot-de-passe-factice");
    }

    public UtilisateurResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();

        if (utilisateurRepository.existsByEmail(email)) {
            throw new EmailDejaUtiliseException(email);
        }

        Utilisateur utilisateur = new Utilisateur(
                request.nom().trim(),
                email,
                passwordEncoder.encode(request.motDePasse()),
                Role.UTILISATEUR   // rôle imposé par le serveur, jamais par le client
        );

        return UtilisateurResponse.from(utilisateurRepository.save(utilisateur));
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email).orElse(null);

        String hashAComparer = (utilisateur != null) ? utilisateur.getMotDePasse() : hashFactice;
        boolean motDePasseOk = passwordEncoder.matches(request.motDePasse(), hashAComparer);

        if (utilisateur == null || !motDePasseOk) {
            throw new IdentifiantsInvalidesException();
        }

        String token = jwtService.generateToken(utilisateur);
        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationSeconds(),
                UtilisateurResponse.from(utilisateur)
        );
    }
}