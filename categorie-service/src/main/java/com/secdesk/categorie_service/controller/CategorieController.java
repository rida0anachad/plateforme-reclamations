package com.secdesk.categorie_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.secdesk.categorie_service.dto.CategorieRequest;
import com.secdesk.categorie_service.dto.CategorieResponse;
import com.secdesk.categorie_service.exception.AccesInterditException;
import com.secdesk.categorie_service.service.CategorieService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/categories")
public class CategorieController {

    private static final String HEADER_ROLE = "X-User-Role";

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    private void exigerAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new AccesInterditException();
        }
    }

    @GetMapping
    public List<CategorieResponse> lister() {
        return categorieService.lister();
    }

    @GetMapping("/{id}")
    public CategorieResponse trouver(@PathVariable Long id) {
        return categorieService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategorieResponse creer(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @Valid @RequestBody CategorieRequest request) {
        exigerAdmin(role);
        return categorieService.creer(request);
    }

    @PutMapping("/{id}")
    public CategorieResponse modifier(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id,
            @Valid @RequestBody CategorieRequest request) {
        exigerAdmin(role);
        return categorieService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id) {
        exigerAdmin(role);
        categorieService.supprimer(id);
    }
}