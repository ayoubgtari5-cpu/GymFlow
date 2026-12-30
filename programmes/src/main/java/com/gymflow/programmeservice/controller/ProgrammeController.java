package com.gymflow.programmeservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.programmeservice.dto.*;
import com.gymflow.programmeservice.service.ProgrammePdfService;
import com.gymflow.programmeservice.service.ProgrammeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/programmes")
@Tag(name = "Programmes", description = "Programmes d'entrainement, affectation, seances, avancement et export PDF")
public class ProgrammeController {

    private final ProgrammeService programmeService;
    private final ProgrammePdfService pdfService;

    public ProgrammeController(ProgrammeService programmeService, ProgrammePdfService pdfService) {
        this.programmeService = programmeService;
        this.pdfService = pdfService;
    }

    // ------------------------------------------------------------------ CRUD

    @GetMapping
    @Operation(summary = "Lister les programmes", description = "Filtres optionnels : membreId et coachId.")
    public List<ProgrammeResponse> findAll(@RequestParam(required = false) Long membreId,
                                           @RequestParam(required = false) Long coachId) {
        return programmeService.search(membreId, coachId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un programme avec ses exercices")
    @ApiResponse(responseCode = "200", description = "Programme trouve")
    @ApiResponse(responseCode = "404", description = "Programme introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ProgrammeResponse findById(@PathVariable Long id) {
        return programmeService.findById(id);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping
    @Operation(summary = "Creer un programme", description = "exerciceIds est optionnel.")
    @ApiResponse(responseCode = "201", description = "Programme cree")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<ProgrammeResponse> create(@Valid @RequestBody ProgrammeRequest request) {
        ProgrammeResponse created = programmeService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier un programme",
            description = "Si exerciceIds est fourni, il remplace la liste des exercices.")
    @ApiResponse(responseCode = "200", description = "Programme modifie")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Programme introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ProgrammeResponse update(@PathVariable Long id, @Valid @RequestBody ProgrammeRequest request) {
        return programmeService.update(id, request);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un programme", description = "Supprime aussi ses seances.")
    @ApiResponse(responseCode = "204", description = "Programme supprime")
    @ApiResponse(responseCode = "404", description = "Programme introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        programmeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // --------------------------------------------------- affectation membre

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PatchMapping("/{id}/membre")
    @Operation(summary = "Affecter le programme a un membre",
            description = "Seul le coach auteur du programme peut l'affecter (403 sinon).")
    @ApiResponse(responseCode = "200", description = "Programme affecte")
    @ApiResponse(responseCode = "403", description = "Le coach n'est pas l'auteur du programme",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Programme introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ProgrammeResponse affecterMembre(@PathVariable Long id, @Valid @RequestBody AffectationRequest request) {
        return programmeService.affecterMembre(id, request);
    }

    // --------------------------------------------- exercices du programme

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping("/{id}/exercices/{exerciceId}")
    @Operation(summary = "Ajouter un exercice au programme")
    @ApiResponse(responseCode = "200", description = "Exercice ajoute")
    @ApiResponse(responseCode = "404", description = "Programme ou exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Exercice deja dans le programme",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ProgrammeResponse ajouterExercice(@PathVariable Long id, @PathVariable Long exerciceId) {
        return programmeService.ajouterExercice(id, exerciceId);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @DeleteMapping("/{id}/exercices/{exerciceId}")
    @Operation(summary = "Retirer un exercice du programme", description = "Supprime aussi ses seances cochees.")
    @ApiResponse(responseCode = "200", description = "Exercice retire")
    @ApiResponse(responseCode = "404", description = "Programme ou exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ProgrammeResponse retirerExercice(@PathVariable Long id, @PathVariable Long exerciceId) {
        return programmeService.retirerExercice(id, exerciceId);
    }

    // ------------------------------------------------ seances et avancement

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @PostMapping("/{id}/seances")
    @Operation(summary = "Cocher une seance",
            description = "L'exercice doit faire partie du programme, le programme doit etre affecte a un membre.")
    @ApiResponse(responseCode = "201", description = "Seance cochee")
    @ApiResponse(responseCode = "400", description = "Semaine hors programme ou exercice absent du programme",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Programme ou exercice introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Seance deja cochee ou programme non affecte",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<SeanceResponse> cocherSeance(@PathVariable Long id, @Valid @RequestBody SeanceRequest request) {
        SeanceResponse created = programmeService.cocherSeance(id, request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{seanceId}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}/seances")
    @Operation(summary = "Lister les seances cochees du programme")
    public List<SeanceResponse> getSeances(@PathVariable Long id) {
        return programmeService.getSeances(id);
    }

    @PreAuthorize("hasAnyRole('coach', 'admin')")
    @DeleteMapping("/{id}/seances/{seanceId}")
    @Operation(summary = "Decocher une seance")
    @ApiResponse(responseCode = "204", description = "Seance decochee")
    @ApiResponse(responseCode = "404", description = "Programme ou seance introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> decocherSeance(@PathVariable Long id, @PathVariable Long seanceId) {
        programmeService.decocherSeance(id, seanceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/avancement")
    @Operation(summary = "Avancement du programme",
            description = "Seances cochees / (duree en semaines x nombre d'exercices), global et par semaine.")
    public AvancementResponse getAvancement(@PathVariable Long id) {
        return programmeService.getAvancement(id);
    }

    // ------------------------------------------------------------ export PDF

    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    @Operation(summary = "Exporter le programme en PDF")
    @ApiResponse(responseCode = "200", description = "Fichier PDF")
    @ApiResponse(responseCode = "404", description = "Programme introuvable")
    public ResponseEntity<byte[]> exportPdf(@PathVariable Long id) {
        byte[] pdf = pdfService.export(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=programme-" + id + ".pdf")
                .body(pdf);
    }
}
