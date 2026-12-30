package com.gymflow.performanceservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.performanceservice.dto.MesureRequest;
import com.gymflow.performanceservice.dto.MesureResponse;
import com.gymflow.performanceservice.service.MesureService;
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
@RequestMapping("/api/mesures")
@Tag(name = "Mesures", description = "Mesures corporelles, IMC calcule et courbe d'evolution")
public class MesureController {

    private final MesureService mesureService;

    public MesureController(MesureService mesureService) {
        this.mesureService = mesureService;
    }

    @GetMapping
    @Operation(summary = "Courbe d'evolution", description = "Mesures d'un membre triees par date (toutes si membreId est absent).")
    public List<MesureResponse> findAll(@RequestParam(required = false) Long membreId) {
        return mesureService.search(membreId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une mesure")
    @ApiResponse(responseCode = "200", description = "Mesure trouvee")
    @ApiResponse(responseCode = "404", description = "Mesure introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public MesureResponse findById(@PathVariable String id) {
        return mesureService.findById(id);
    }

    @PreAuthorize("hasAnyRole('membre', 'coach', 'admin')")
    @PostMapping
    @Operation(summary = "Ajouter une mesure", description = "L'IMC est calcule ; les objectifs atteints passent ATTEINT.")
    @ApiResponse(responseCode = "201", description = "Mesure ajoutee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<MesureResponse> create(@Valid @RequestBody MesureRequest request) {
        MesureResponse created = mesureService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasAnyRole('membre', 'coach', 'admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier une mesure", description = "L'IMC est recalcule.")
    @ApiResponse(responseCode = "200", description = "Mesure modifiee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Mesure introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public MesureResponse update(@PathVariable String id, @Valid @RequestBody MesureRequest request) {
        return mesureService.update(id, request);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une mesure")
    @ApiResponse(responseCode = "204", description = "Mesure supprimee")
    @ApiResponse(responseCode = "404", description = "Mesure introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable String id) {
        mesureService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
