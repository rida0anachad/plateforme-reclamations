package com.secdesk.reclamation_service.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.secdesk.reclamation_service.dto.ChangementStatutRequest;
import com.secdesk.reclamation_service.dto.AffectationRequest;
import com.secdesk.reclamation_service.dto.HistoriqueResponse;
import com.secdesk.reclamation_service.dto.ReclamationRequest;
import com.secdesk.reclamation_service.dto.ReclamationResponse;
import com.secdesk.reclamation_service.exception.NonAuthentifieException;
import com.secdesk.reclamation_service.service.Appelant;
import com.secdesk.reclamation_service.service.ReclamationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/reclamations")
public class ReclamationController {

    private static final String HEADER_ID = "X-User-Id";
    private static final String HEADER_ROLE = "X-User-Role";

    private final ReclamationService reclamationService;

    public ReclamationController(ReclamationService reclamationService) {
        this.reclamationService = reclamationService;
    }

    // Les en-têtes sont remplis par la Gateway à partir du JWT (Phase 7)
    private Appelant appelant(Long id, String role) {
        if (id == null || role == null || role.isBlank()) {
            throw new NonAuthentifieException();
        }
        return new Appelant(id, role);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReclamationResponse deposer(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @Valid @RequestBody ReclamationRequest request) {
        return reclamationService.deposer(appelant(userId, role), request);
    }

    @GetMapping("/mes")
    public List<ReclamationResponse> mesReclamations(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role) {
        return reclamationService.mesReclamations(appelant(userId, role));
    }

    @GetMapping
    public List<ReclamationResponse> lister(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role) {
        return reclamationService.lister(appelant(userId, role));
    }

    @GetMapping("/{id}")
    public ReclamationResponse trouver(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id) {
        return reclamationService.trouver(appelant(userId, role), id);
    }

    @PutMapping("/{id}/statut")
    public ReclamationResponse changerStatut(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id,
            @Valid @RequestBody ChangementStatutRequest request) {
        return reclamationService.changerStatut(appelant(userId, role), id, request);
    }

    @GetMapping("/{id}/historique")
    public List<HistoriqueResponse> historique(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id) {
        return reclamationService.historique(appelant(userId, role), id);
    }

    @PutMapping("/{id}/affectation")
    public ReclamationResponse affecter(
            @RequestHeader(value = HEADER_ID, required = false) Long userId,
            @RequestHeader(value = HEADER_ROLE, required = false) String role,
            @PathVariable Long id,
            @Valid @RequestBody AffectationRequest request) {
        return reclamationService.affecter(appelant(userId, role), id, request);
    }
}