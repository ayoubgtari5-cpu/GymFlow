package com.gymflow.equipementservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.equipementservice.dto.EquipementRequest;
import com.gymflow.equipementservice.dto.EquipementResponse;
import com.gymflow.equipementservice.dto.MaintenanceResponse;
import com.gymflow.equipementservice.entity.EtatEquipement;
import com.gymflow.equipementservice.service.EquipementService;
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
@RequestMapping("/api/equipements")
@Tag(name = "Equipements", description = "Parc de machines : CRUD, filtres par etat et categorie, historique des pannes")
public class EquipementController {

    private final EquipementService equipementService;

    public EquipementController(EquipementService equipementService) {
        this.equipementService = equipementService;
    }

    @GetMapping
    @Operation(summary = "Lister et filtrer les equipements", description = "Filtres optionnels : etat et categorie.")
    public List<EquipementResponse> findAll(@RequestParam(required = false) EtatEquipement etat,
                                            @Parameter(example = "cardio") @RequestParam(required = false) String categorie) {
        return equipementService.search(etat, categorie);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un equipement", description = "Utilise par le microservice Programmes pour connaitre l'etat.")
    @ApiResponse(responseCode = "200", description = "Equipement trouve")
    @ApiResponse(responseCode = "404", description = "Equipement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public EquipementResponse findById(@PathVariable Long id) {
        return equipementService.findById(id);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping
    @Operation(summary = "Ajouter un equipement", description = "Un nouvel equipement est EN_SERVICE.")
    @ApiResponse(responseCode = "201", description = "Equipement ajoute")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<EquipementResponse> create(@Valid @RequestBody EquipementRequest request) {
        EquipementResponse created = equipementService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un equipement", description = "L'etat n'est pas modifiable ici : il depend des maintenances.")
    @ApiResponse(responseCode = "200", description = "Equipement modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Equipement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public EquipementResponse update(@PathVariable Long id, @Valid @RequestBody EquipementRequest request) {
        return equipementService.update(id, request);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un equipement", description = "Supprime aussi son historique de maintenances.")
    @ApiResponse(responseCode = "204", description = "Equipement supprime")
    @ApiResponse(responseCode = "404", description = "Equipement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        equipementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/pannes")
    @Operation(summary = "Historique des pannes d'un equipement")
    @ApiResponse(responseCode = "200", description = "Historique")
    @ApiResponse(responseCode = "404", description = "Equipement introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public List<MaintenanceResponse> getPannes(@PathVariable Long id) {
        return equipementService.getPannes(id);
    }
}
