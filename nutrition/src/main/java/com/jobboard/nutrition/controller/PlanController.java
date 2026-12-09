package com.jobboard.nutrition.controller;

import com.jobboard.nutrition.dto.AffectationMembreRequest;
import com.jobboard.nutrition.dto.PlanRequest;
import com.jobboard.nutrition.dto.PlanResponse;
import com.jobboard.nutrition.dto.TotauxResponse;
import com.jobboard.nutrition.service.PlanPdfService;
import com.jobboard.nutrition.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
@RequestMapping("/api/plans")
public class PlanController {
    private final PlanService planService;
    private final PlanPdfService planPdfService;

    public PlanController(PlanService planService, PlanPdfService planPdfService) {
        this.planService = planService;
        this.planPdfService = planPdfService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public ResponseEntity<PlanResponse> creer(@Valid @RequestBody PlanRequest request,
                                              JwtAuthenticationToken authentication,
                                              UriComponentsBuilder uriBuilder) {
        PlanResponse plan = planService.creer(request, authentication.getName());
        return ResponseEntity.created(uriBuilder.path("/api/plans/{id}").buildAndExpand(plan.id()).toUri())
                .body(plan);
    }

    @GetMapping
    public List<PlanResponse> rechercher(@RequestParam(required = false) String objectif) {
        return planService.rechercher(objectif);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public PlanResponse modifier(@PathVariable Long id, @Valid @RequestBody PlanRequest request,
                                 JwtAuthenticationToken authentication) {
        return planService.modifier(id, request, authentication.getName(), isAdmin(authentication));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, JwtAuthenticationToken authentication) {
        planService.supprimer(id, authentication.getName(), isAdmin(authentication));
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/membre")
    @PreAuthorize("hasAnyRole('COACH', 'ADMIN')")
    public PlanResponse affecter(@PathVariable Long id, @Valid @RequestBody AffectationMembreRequest request,
                                 JwtAuthenticationToken authentication) {
        return planService.affecter(id, request.membreId(), authentication.getName(), isAdmin(authentication));
    }

    @GetMapping("/{id}/totaux")
    public TotauxResponse totaux(@PathVariable Long id) {
        return planService.calculerTotaux(id);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        byte[] content = planPdfService.generer(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("plan-" + id + ".pdf").build().toString())
                .body(content);
    }

    private boolean isAdmin(JwtAuthenticationToken authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
