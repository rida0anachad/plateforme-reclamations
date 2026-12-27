package com.secdesk.categorie_service.config;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.secdesk.categorie_service.entity.Categorie;
import com.secdesk.categorie_service.repository.CategorieRepository;

@Component
public class CategorieInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CategorieInitializer.class);

    private final CategorieRepository categorieRepository;

    public CategorieInitializer(CategorieRepository categorieRepository) {
        this.categorieRepository = categorieRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (categorieRepository.count() > 0) {
            return;
        }

        List<Categorie> categories = List.of(
                new Categorie("Phishing & Ingénierie sociale",
                        "Emails ou messages suspects, tentatives d'hameçonnage et de manipulation"),
                new Categorie("Gestion des accès & IAM",
                        "Compte verrouillé, suspicion d'intrusion, perte d'accès VPN ou de certificat"),
                new Categorie("Réseau & Pare-feu",
                        "Blocage abusif par le pare-feu, anomalies d'accès ou de connexion réseau"),
                new Categorie("Poste de travail & Malware",
                        "Comportement anormal d'un poste, logiciel malveillant, rançongiciel"),
                new Categorie("Confidentialité & Données",
                        "Fuite ou exposition de données, accès non autorisé à des informations")
        );

        categorieRepository.saveAll(categories);
        log.info("{} categories initiales creees", categories.size());
    }
}