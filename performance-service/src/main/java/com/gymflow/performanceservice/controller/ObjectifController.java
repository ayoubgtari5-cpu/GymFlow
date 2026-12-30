package com.gymflow.performanceservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.performanceservice.document.StatutObjectif;
import com.gymflow.performanceservice.dto.ObjectifRequest;
import com.gymflow.performanceservice.dto.ObjectifResponse;
import com.gymflow.performanceservice.dto.StatutRequest;
import com.gymflow.performanceservice.service.ObjectifService;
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
@RequestMapping("/api/objectifs")
@Tag(name = "Objectifs", description = "Objectifs des membres et pourcentage d'atteinte")
public class ObjectifController {

    private final ObjectifService objectifService;

    public ObjectifController(ObjectifService objectifService) {
        this.objectifService = objectifService;
    }

    @GetMapping
    @Operation(summary = "Lister les objectifs avec leur pourcentage d'atteinte",
            description = "Filtres optionnels : membreId et statut. Appele par le microservice Nutrition.")
    public List<ObjectifResponse> findAll(@RequestParam(required = false) Long membreId,
                                          @RequestParam(required = false) StatutObjectif statut) {
        return objectifService.search(membreId, statut);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un objectif")
    @ApiResponse(responseCode = "200", description = "Objectif trouve")
    @ApiResponse(responseCode = "404", description = "Objectif introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ObjectifResponse findById(@PathVariable String id) {
        return objectifService.findById(id);
    }

    @PreAuthorize("hasAnyRole('membre', 'coach', 'admin')")
    @PostMapping
    @Operation(summary = "Creer un objectif",
            description = "Sans valeurInitiale, elle est prise sur la derniere mesure du membre (400 s'il n'en a aucune).")
    @ApiResponse(responseCode = "201", description = "Objectif cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides ou aucune mesure de reference",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ObjectifResponse> create(@Valid @RequestBody ObjectifRequest request) {
        ObjectifResponse created = objectifService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasAnyRole('membre', 'coach', 'admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un objectif")
    @ApiResponse(responseCode = "200", description = "Objectif modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Objectif introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ObjectifResponse update(@PathVariable String id, @Valid @RequestBody ObjectifRequest request) {
        return objectifService.update(id, request);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un objectif")
    @ApiResponse(responseCode = "204", description = "Objectif supprime")
    @ApiResponse(responseCode = "404", description = "Objectif introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable String id) {
        objectifService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('membre', 'coach', 'admin')")
    @PatchMapping("/{id}/statut")
    @Operation(summary = "Abandonner ou valider un objectif",
            description = "Seul un objectif EN_COURS peut passer ABANDONNE ou ATTEINT.")
    @ApiResponse(responseCode = "200", description = "Statut modifie")
    @ApiResponse(responseCode = "404", description = "Objectif introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Objectif deja clos",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ObjectifResponse changerStatut(@PathVariable String id, @Valid @RequestBody StatutRequest request) {
        return objectifService.changerStatut(id, request.statut());
    }
}
