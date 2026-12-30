package com.gymflow.equipementservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.equipementservice.dto.MaintenanceRequest;
import com.gymflow.equipementservice.dto.MaintenanceResponse;
import com.gymflow.equipementservice.dto.MaintenanceUpdateRequest;
import com.gymflow.equipementservice.dto.StatutRequest;
import com.gymflow.equipementservice.entity.StatutMaintenance;
import com.gymflow.equipementservice.service.MaintenanceService;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/maintenances")
@Tag(name = "Maintenances", description = "Signalement des pannes et suivi des reparations")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    @Operation(summary = "Lister les maintenances", description = "Filtres optionnels : statut et equipementId.")
    public List<MaintenanceResponse> findAll(@RequestParam(required = false) StatutMaintenance statut,
                                             @RequestParam(required = false) Long equipementId) {
        return maintenanceService.search(statut, equipementId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une maintenance")
    @ApiResponse(responseCode = "200", description = "Maintenance trouvee")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public MaintenanceResponse findById(@PathVariable Long id) {
        return maintenanceService.findById(id);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping
    @Operation(summary = "Signaler une panne", description = "Ouvre une maintenance et passe l'equipement HORS_SERVICE.")
    @ApiResponse(responseCode = "201", description = "Panne signalee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Equipement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<MaintenanceResponse> signalerPanne(@Valid @RequestBody MaintenanceRequest request) {
        MaintenanceResponse created = maintenanceService.signalerPanne(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier une maintenance", description = "Description et date de signalement.")
    @ApiResponse(responseCode = "200", description = "Maintenance modifiee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public MaintenanceResponse update(@PathVariable Long id, @Valid @RequestBody MaintenanceUpdateRequest request) {
        return maintenanceService.update(id, request);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut",
            description = "EN_COURS ou TERMINEE. Quand plus aucune panne n'est ouverte, l'equipement repasse EN_SERVICE.")
    @ApiResponse(responseCode = "200", description = "Statut modifie")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Transition impossible (deja terminee, retour a OUVERTE...)",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public MaintenanceResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request) {
        return maintenanceService.changerStatut(id, request.statut());
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une maintenance", description = "Peut remettre l'equipement EN_SERVICE.")
    @ApiResponse(responseCode = "204", description = "Maintenance supprimee")
    @ApiResponse(responseCode = "404", description = "Maintenance introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        maintenanceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
