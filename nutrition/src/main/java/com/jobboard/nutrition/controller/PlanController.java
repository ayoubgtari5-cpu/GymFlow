package com.jobboard.nutrition.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.jobboard.nutrition.dto.ObjectifPerformance;

import com.jobboard.nutrition.dto.AffectationMembreRequest;
import com.jobboard.nutrition.dto.PlanRequest;
import com.jobboard.nutrition.dto.PlanResponse;
import com.jobboard.nutrition.dto.ProduitBoutique;
import com.jobboard.nutrition.dto.TotauxResponse;
import com.jobboard.nutrition.service.PlanPdfService;
import com.jobboard.nutrition.service.PlanService;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping
    public ResponseEntity<PlanResponse> creer(@Valid @RequestBody PlanRequest request,
                                              @RequestParam(defaultValue = "coach-1") String coachId,
                                              UriComponentsBuilder uriBuilder) {
        PlanResponse plan = planService.creer(request, coachId);
        return ResponseEntity.created(uriBuilder.path("/api/plans/{id}").buildAndExpand(plan.id()).toUri())
                .body(plan);
    }

    @GetMapping
    public List<PlanResponse> rechercher(@RequestParam(required = false) String objectif) {
        return planService.rechercher(objectif);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PutMapping("/{id}")
    public PlanResponse modifier(@PathVariable Long id, @Valid @RequestBody PlanRequest request,
                                 @RequestParam(defaultValue = "coach-1") String coachId) {
        return planService.modifier(id, request, coachId, false);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "coach-1") String coachId) {
        planService.supprimer(id, coachId, false);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PatchMapping("/{id}/membre")
    public PlanResponse affecter(@PathVariable Long id, @Valid @RequestBody AffectationMembreRequest request,
                                 @RequestParam(defaultValue = "coach-1") String coachId) {
        return planService.affecter(id, request.membreId(), coachId, false);
    }

    /** OpenFeign -> performance-service : objectifs du membre du plan (filtre statut optionnel). */
    @GetMapping("/{id}/objectifs")
    public List<ObjectifPerformance> objectifsDuMembre(@PathVariable Long id,
                                                       @RequestParam(required = false) String statut) {
        return planService.objectifsDuMembre(id, statut);
    }

    /** OpenFeign -> boutique-service (NestJS) : complements disponibles a suggerer avec le plan. */
    @GetMapping("/{id}/complements")
    public List<ProduitBoutique> complements(@PathVariable Long id) {
        return planService.complementsSuggeres(id);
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

}
