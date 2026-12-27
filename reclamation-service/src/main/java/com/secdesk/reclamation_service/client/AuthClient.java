package com.secdesk.reclamation_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "auth-service" = spring.application.name du service, résolu via Eureka
@FeignClient(name = "auth-service")
public interface AuthClient {

    @GetMapping("/auth/internal/users/{id}")
    UtilisateurDto trouver(@PathVariable("id") Long id);
}