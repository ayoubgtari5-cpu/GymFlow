package com.gymflow.abonnementservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;

import com.gymflow.abonnementservice.dto.FormuleRequest;
import com.gymflow.abonnementservice.dto.FormuleResponse;
import com.gymflow.abonnementservice.service.FormuleService;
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
@RequestMapping("/api/formules")
@Tag(name = "Formules", description = "Offres d'abonnement de la salle : prix, duree, acces aux cours collectifs")
public class FormuleController {

    private final FormuleService formuleService;

    public FormuleController(FormuleService formuleService) {
        this.formuleService = formuleService;
    }

    @GetMapping
    @Operation(summary = "Lister les formules", description = "Filtre optionnel : active=true pour les formules proposees.")
    public List<FormuleResponse> findAll(@RequestParam(required = false) Boolean active) {
        return formuleService.findAll(active);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une formule")
    @ApiResponse(responseCode = "200", description = "Formule trouvee")
    @ApiResponse(responseCode = "404", description = "Formule introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FormuleResponse findById(@PathVariable Long id) {
        return formuleService.findById(id);
    }

    @PreAuthorize("hasRole('admin')")
    @PostMapping
    @Operation(summary = "Creer une formule")
    @ApiResponse(responseCode = "201", description = "Formule creee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Nom deja utilise",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<FormuleResponse> create(@Valid @RequestBody FormuleRequest request) {
        FormuleResponse created = formuleService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PreAuthorize("hasRole('admin')")
    @PutMapping("/{id}")
    @Operation(summary = "Modifier une formule", description = "active=false retire la formule des nouvelles souscriptions.")
    @ApiResponse(responseCode = "200", description = "Formule modifiee")
    @ApiResponse(responseCode = "400", description = "Donnees invalides",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Formule introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Nom deja utilise",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public FormuleResponse update(@PathVariable Long id, @Valid @RequestBody FormuleRequest request) {
        return formuleService.update(id, request);
    }

    @PreAuthorize("hasRole('admin')")
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une formule", description = "Refuse (409) si la formule a deja ete souscrite.")
    @ApiResponse(responseCode = "204", description = "Formule supprimee")
    @ApiResponse(responseCode = "404", description = "Formule introuvable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Formule deja souscrite",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        formuleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
