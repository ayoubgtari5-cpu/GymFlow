package com.gymflow.programmeservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.programmeservice.client.EquipementDto;

import com.gymflow.programmeservice.dto.ExerciceRequest;
import com.gymflow.programmeservice.dto.ExerciceResponse;
import com.gymflow.programmeservice.entity.Niveau;
import com.gymflow.programmeservice.service.ExerciceService;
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
@RequestMapping("/api/exercices")
@Tag(name = "Exercices", description = "CRUD des exercices, filtres par muscle et par niveau")
public class ExerciceController {

    private final ExerciceService exerciceService;

    public ExerciceController(ExerciceService exerciceService) {
        this.exerciceService = exerciceService;
    }

    @GetMapping
    @Operation(summary = "Lister les exercices", description = "Filtres optionnels : muscle (ex : pectoraux) et niveau.")
    public List<ExerciceResponse> findAll(
            @Parameter(example = "pectoraux") @RequestParam(required = false) String muscle,
            @RequestParam(required = false) Niveau niveau) {
        return exerciceService.search(muscle, niveau);
    }

    // ------------------------------------------------ OpenFeign -> equipement-service

    @GetMapping("/equipements")
    @Operation(summary = "Lister les equipements (OpenFeign)",
            description = "Communication synchrone : Programmes appelle equipement-service par Feign.")
    public List<EquipementDto> listerEquipements() {
        return exerciceService.listerEquipements();
    }

    @GetMapping("/{id}/equipement")
    @Operation(summary = "Equipement utilise par un exercice (OpenFeign)",
            description = "Lit l'equipementId de l'exercice puis demande l'equipement a equipement-service.")
    @ApiResponse(responseCode = "200", description = "Equipement trouve dans equipement-service")
    @ApiResponse(responseCode = "404", description = "Exercice introuvable, sans equipement, ou equipement inexistant",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public EquipementDto equipementDeLExercice(@PathVariable Long id) {
        return exerciceService.equipementDeLExercice(id);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un exercice")
    @ApiResponse(responseCode = "200", description = "Exercice trouve")
    @ApiResponse(responseCode = "404", description = "Exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ExerciceResponse findById(@PathVariable Long id) {
        return exerciceService.findById(id);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping
    @Operation(summary = "Creer un exercice")
    @ApiResponse(responseCode = "201", description = "Exercice cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ExerciceResponse> create(@Valid @RequestBody ExerciceRequest request) {
        ExerciceResponse created = exerciceService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un exercice")
    @ApiResponse(responseCode = "200", description = "Exercice modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ExerciceResponse update(@PathVariable Long id, @Valid @RequestBody ExerciceRequest request) {
        return exerciceService.update(id, request);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un exercice", description = "409 si l'exercice est utilise dans un programme.")
    @ApiResponse(responseCode = "204", description = "Exercice supprime")
    @ApiResponse(responseCode = "404", description = "Exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Exercice utilise dans un programme",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        exerciceService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
