package com.gymflow.equipementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Signaler une panne : ouvre une maintenance et passe l'equipement hors service")
public record MaintenanceRequest(
        @Schema(example = "1") @NotNull(message = "equipementId is required") @Positive Long equipementId,
        @Schema(example = "La courroie du tapis patine") @NotBlank(message = "descriptionPanne is required")
        @Size(max = 500) String descriptionPanne,
        @Schema(description = "Facultative : date du jour par defaut", example = "2026-12-08")
        @PastOrPresent LocalDate dateSignalement,
        @Schema(description = "Membre ou coach qui signale (lu dans le JWT plus tard)", example = "1")
        @Positive Long signaleParId
) {
}
