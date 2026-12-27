package com.secdesk.auth_service.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.secdesk.auth_service.entity.Role;
import com.secdesk.auth_service.entity.Utilisateur;
import com.secdesk.auth_service.repository.UtilisateurRepository;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminNom;
    private final String adminEmail;
    private final String adminPassword;

    public AdminInitializer(UtilisateurRepository utilisateurRepository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.nom}") String adminNom,
                            @Value("${app.admin.email}") String adminEmail,
                            @Value("${app.admin.password}") String adminPassword) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminNom = adminNom;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        Utilisateur admin = new Utilisateur(
                adminNom,
                adminEmail.trim().toLowerCase(),
                passwordEncoder.encode(adminPassword),
                Role.ADMIN
        );
        utilisateurRepository.save(admin);
        log.info("Compte ADMIN initial cree : {}", admin.getEmail());
    }
}