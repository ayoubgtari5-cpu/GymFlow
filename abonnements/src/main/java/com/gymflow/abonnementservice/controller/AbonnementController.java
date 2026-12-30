package com.gymflow.abonnementservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.abonnementservice.dto.AbonnementRequest;
import com.gymflow.abonnementservice.dto.AbonnementResponse;
import com.gymflow.abonnementservice.dto.AbonnementUpdateRequest;
import com.gymflow.abonnementservice.dto.StatutRequest;
import com.gymflow.abonnementservice.entity.StatutAbonnement;
import com.gymflow.abonnementservice.service.AbonnementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/abonnements")
@Tag(name = "Abonnements", description = "Souscriptions des membres : creation, suivi, suspension, resiliation")
public class AbonnementController {

    private final AbonnementService abonnementService;

    public AbonnementController(AbonnementService abonnementService) {
        this.abonnementService = abonnementService;
    }

    @GetMapping
    @Operation(summary = "Lister et filtrer les abonnements", description = "Filtres optionnels : statut, membreId, formuleId.")
    public List<AbonnementResponse> search(@RequestParam(required = false) StatutAbonnement statut,
                                           @Parameter(example = "membre-demo-1") @RequestParam(required = false) String membreId,
                                           @RequestParam(required = false) Long formuleId) {
        return abonnementService.search(statut, membreId, formuleId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un abonnement")
    @ApiResponse(responseCode = "200", description = "Abonnement trouve")
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse findById(@PathVariable Long id) {
        return abonnementService.findById(id);
    }

    @GetMapping("/membre/{membreId}/actif")
    @Operation(summary = "Abonnement actif d'un membre",
            description = "Appele par Cours (OpenFeign) avant une inscription. Un abonnement suspendu n'est pas actif.")
    @ApiResponse(responseCode = "200", description = "Le membre a un abonnement actif aujourd'hui")
    @ApiResponse(responseCode = "404", description = "Aucun abonnement actif",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse findActif(@PathVariable String membreId) {
        return abonnementService.findActif(membreId);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping
    @Operation(summary = "Souscrire un abonnement", description = "La date de fin est calculee a partir de la duree de la formule.")
    @ApiResponse(responseCode = "201", description = "Abonnement cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides ou formule plus proposee",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Formule introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Le membre a deja un abonnement en cours",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<AbonnementResponse> souscrire(@Valid @RequestBody AbonnementRequest request) {
        AbonnementResponse created = abonnementService.souscrire(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un abonnement en cours", description = "Formule, date de debut, renouvellement, e-mail.")
    @ApiResponse(responseCode = "200", description = "Abonnement modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Abonnement ou formule introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Abonnement resilie ou expire",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse modifier(@PathVariable Long id, @Valid @RequestBody AbonnementUpdateRequest request) {
        return abonnementService.modifier(id, request);
    }

    @PreAuthorize("hasRole('admin')")
    @PatchMapping("/{id}/statut")
    @Operation(summary = "Suspendre, reprendre ou resilier",
            description = "SUSPENDU, ACTIF (reprise, la fin est repoussee des jours suspendus) ou RESILIE "
                    + "(publie abonnement.resilie sur RabbitMQ).")
    @ApiResponse(responseCode = "200", description = "Statut modifie")
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Transition interdite",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public AbonnementResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return abonnementService.changerStatut(id, request.statut());
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un abonnement", description = "Suppression administrative, sans evenement publie.")
    @ApiResponse(responseCode = "204", description = "Abonnement supprime")
    @ApiResponse(responseCode = "404", description = "Abonnement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        abonnementService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
