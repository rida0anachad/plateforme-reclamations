package com.secdesk.auth_service.controller;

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

import com.secdesk.auth_service.dto.CreateUserRequest;
import com.secdesk.auth_service.dto.UpdateRoleRequest;
import com.secdesk.auth_service.dto.UtilisateurResponse;
import com.secdesk.auth_service.exception.AccesInterditException;
import com.secdesk.auth_service.service.UtilisateurService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class UtilisateurController {

    private static final String HEADER_ROLE = "X-User-Role";
    private static final String HEADER_ID = "X-User-Id";

    private final UtilisateurService utilisateurService;

    public UtilisateurController(UtilisateurService utilisateurService) {
        this.utilisateurService = utilisateurService;
    }

    private void exigerAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new AccesInterditException();
        }
    }

    @GetMapping("/users")
    public List<UtilisateurResponse> lister(
            @RequestHeader(value = HEADER_ROLE, required = false) String role) {
        exigerAdmin(role);
        return utilisateurService.lister();
    }

    @GetMapping("/users/responsables")
    public List<UtilisateurResponse> listerResponsables(
            @RequestHeader(value = HEADER_ROLE, required = false) String role) {
        exigerAdmin(role);
        return utilisateurService.listerResponsables();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurResponse creer(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @Valid @RequestBody CreateUserRequest request) {
        exigerAdmin(role);
        return utilisateurService.creer(request);
    }

    @PutMapping("/users/{id}/role")
    public UtilisateurResponse changerRole(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @RequestHeader(value = HEADER_ID, required = false) Long acteurId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {
        exigerAdmin(role);
        return utilisateurService.changerRole(id, request.role(), acteurId);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @RequestHeader(value = HEADER_ID, required = false) Long acteurId,
            @PathVariable Long id) {
        exigerAdmin(role);
        utilisateurService.supprimer(id, acteurId);
    }

    // Utilisé par les autres services (OpenFeign). La Gateway bloquera /auth/internal/** (Phase 7).
    @GetMapping("/internal/users/{id}")
    public UtilisateurResponse trouverPourService(@PathVariable Long id) {
        return utilisateurService.trouver(id);
    }
}