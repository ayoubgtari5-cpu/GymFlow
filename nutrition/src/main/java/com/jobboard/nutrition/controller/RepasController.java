package com.jobboard.nutrition.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.jobboard.nutrition.dto.RepasRequest;
import com.jobboard.nutrition.dto.RepasResponse;
import com.jobboard.nutrition.service.RepasService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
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

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping
    public ResponseEntity<RepasResponse> creer(@Valid @RequestBody RepasRequest request,
                                               @RequestParam(defaultValue = "coach-1") String coachId,
                                               UriComponentsBuilder uriBuilder) {
        RepasResponse repas = repasService.creer(request, coachId, false);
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

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PutMapping("/{id}")
    public RepasResponse modifier(@PathVariable Long id, @Valid @RequestBody RepasRequest request,
                                  @RequestParam(defaultValue = "coach-1") String coachId) {
        return repasService.modifier(id, request, coachId, false);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, @RequestParam(defaultValue = "coach-1") String coachId) {
        repasService.supprimer(id, coachId, false);
        return ResponseEntity.noContent().build();
    }

}
