package com.secdesk.reclamation_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// "categorie-service" = spring.application.name du service, résolu via Eureka
@FeignClient(name = "categorie-service")
public interface CategorieClient {

    @GetMapping("/categories/{id}")
    CategorieDto trouver(@PathVariable("id") Long id);
}