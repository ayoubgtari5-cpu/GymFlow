package com.gymflow.abonnementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Modification d'un abonnement en cours. Le membre et le statut ne changent pas ici.")
public record AbonnementUpdateRequest(
        @Schema(example = "2") @NotNull(message = "formuleId est obligatoire") Long formuleId,
        @Schema(example = "2026-12-08") @NotNull(message = "dateDebut est obligatoire") LocalDate dateDebut,
        @Schema(example = "true") @NotNull(message = "renouvellementAutomatique est obligatoire") Boolean renouvellementAutomatique,
        @Schema(example = "membre@gymflow.tn") @Email(message = "adresse e-mail invalide") @Size(max = 150) String membreEmail
) {
}
