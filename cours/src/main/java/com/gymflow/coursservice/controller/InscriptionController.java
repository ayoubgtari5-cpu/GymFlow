package com.gymflow.coursservice.controller;

import com.gymflow.coursservice.abonnement.AbonnementDto;
import com.gymflow.coursservice.abonnement.ConsultationAbonnement;
import com.gymflow.coursservice.dto.InscriptionRequest;
import com.gymflow.coursservice.dto.InscriptionResponse;
import com.gymflow.coursservice.dto.PresenceRequest;
import com.gymflow.coursservice.service.InscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/inscriptions")
public class InscriptionController {

    private final InscriptionService inscriptionService;
    private final ConsultationAbonnement consultationAbonnement;

    public InscriptionController(InscriptionService inscriptionService, ConsultationAbonnement consultationAbonnement) {
        this.inscriptionService = inscriptionService;
        this.consultationAbonnement = consultationAbonnement;
    }

    /** OpenFeign -> abonnement-service : abonnement actif du membre (404 s'il n'en a pas). */
    @GetMapping("/membre/{membreId}/abonnement")
    public AbonnementDto abonnementDuMembre(@PathVariable String membreId) {
        return consultationAbonnement.abonnementActif(membreId);
    }

    @GetMapping
    public List<InscriptionResponse> lister(@RequestParam(required = false) Long coursId) {
        return inscriptionService.lister(coursId);
    }

    @GetMapping("/{id}")
    public InscriptionResponse lire(@PathVariable Long id) {
        return inscriptionService.lire(id);
    }

    @PostMapping
    public ResponseEntity<InscriptionResponse> creer(@Valid @RequestBody InscriptionRequest request) {
        InscriptionResponse inscription = inscriptionService.creer(request);
        return ResponseEntity.created(URI.create("/api/inscriptions/" + inscription.id())).body(inscription);
    }

    @PatchMapping("/{id}")
    public InscriptionResponse pointerPresence(@PathVariable Long id, @Valid @RequestBody PresenceRequest request) {
        return inscriptionService.pointerPresence(id, request.presence());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        inscriptionService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
