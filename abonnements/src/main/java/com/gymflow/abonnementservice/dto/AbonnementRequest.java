package com.gymflow.abonnementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Souscription d'un membre a une formule. La date de fin est calculee par le service.")
public record AbonnementRequest(
        @Schema(description = "Identifiant Keycloak du membre (plus tard lu dans le JWT)", example = "membre-demo-1")
        @NotBlank(message = "membreId est obligatoire") @Size(max = 100) String membreId,
        @Schema(example = "1") @NotNull(message = "formuleId est obligatoire") Long formuleId,
        @Schema(description = "Aujourd'hui si absente", example = "2026-12-08") LocalDate dateDebut,
        @Schema(description = "false si absent", example = "false") Boolean renouvellementAutomatique,
        @Schema(description = "Adresse pour le rappel avant expiration", example = "membre@gymflow.tn")
        @Email(message = "adresse e-mail invalide") @Size(max = 150) String membreEmail
) {
}
