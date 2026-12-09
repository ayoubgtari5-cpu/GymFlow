package com.jobboard.nutrition.controller;

import com.jobboard.nutrition.dto.RepasRequest;
import com.jobboard.nutrition.dto.RepasResponse;
import com.jobboard.nutrition.service.RepasService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/repas")
public class RepasController {
    private final RepasService repasService;

    public RepasController(RepasService repasService) {
        this.repasService = repasService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public ResponseEntity<RepasResponse> creer(@Valid @RequestBody RepasRequest request,
                                               JwtAuthenticationToken authentication,
                                               UriComponentsBuilder uriBuilder) {
        RepasResponse repas = repasService.creer(request, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.created(uriBuilder.path("/api/repas/{id}").buildAndExpand(repas.id()).toUri())
                .body(repas);
    }

    @GetMapping
    public List<RepasResponse> lister(@RequestParam(required = false) Long planId) {
        return repasService.lister(planId);
    }

    @GetMapping("/{id}")
    public RepasResponse obtenir(@PathVariable Long id) {
        return repasService.obtenir(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public RepasResponse modifier(@PathVariable Long id, @Valid @RequestBody RepasRequest request,
                                  JwtAuthenticationToken authentication) {
        return repasService.modifier(id, request, authentication.getName(), isAdmin(authentication));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, JwtAuthenticationToken authentication) {
        repasService.supprimer(id, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(JwtAuthenticationToken authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
