package com.secdesk.reclamation_service.service;

import org.springframework.stereotype.Component;

import com.secdesk.reclamation_service.client.AuthClient;
import com.secdesk.reclamation_service.client.CategorieClient;
import com.secdesk.reclamation_service.client.UtilisateurDto;
import com.secdesk.reclamation_service.exception.RequeteInvalideException;
import com.secdesk.reclamation_service.exception.ServiceIndisponibleException;

import feign.FeignException;

// Vérifications qui nécessitent d'interroger les autres microservices (OpenFeign)
@Component
public class VerificationsExternes {

    private final CategorieClient categorieClient;
    private final AuthClient authClient;

    public VerificationsExternes(CategorieClient categorieClient, AuthClient authClient) {
        this.categorieClient = categorieClient;
        this.authClient = authClient;
    }

    public void verifierCategorie(Long categorieId) {
        try {
            categorieClient.trouver(categorieId);
        } catch (FeignException e) {
            if (e.status() == 404) {
                // categorie-service répond « introuvable » : la catégorie n'existe pas
                throw new RequeteInvalideException("Catégorie invalide : " + categorieId);
            }
            // Service arrêté, injoignable, trop lent ou réponse inattendue
            throw new ServiceIndisponibleException("categorie-service");
        }
    }

    // Le responsable doit exister ET avoir le rôle RESPONSABLE (information officielle d'auth-service)
    public void verifierResponsable(Long responsableId) {
        UtilisateurDto utilisateur;
        try {
            utilisateur = authClient.trouver(responsableId);
        } catch (FeignException e) {
            if (e.status() == 404) {
                throw new RequeteInvalideException(
                        "Responsable invalide : utilisateur introuvable (" + responsableId + ")");
            }
            throw new ServiceIndisponibleException("auth-service");
        }
        if (utilisateur == null || !"RESPONSABLE".equals(utilisateur.role())) {
            throw new RequeteInvalideException(
                    "L'utilisateur " + responsableId + " n'a pas le rôle RESPONSABLE");
        }
    }
}