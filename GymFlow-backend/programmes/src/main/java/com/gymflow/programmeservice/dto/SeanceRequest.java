package com.gymflow.programmeservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Cocher une seance : l'exercice a ete realise pendant la semaine indiquee")
public record SeanceRequest(
        @Schema(example = "1") @NotNull(message = "exerciceId is required") @Positive Long exerciceId,
        @Schema(example = "1") @NotNull(message = "semaine is required") @Min(1) Integer semaine,
        @Schema(description = "Facultative : date du jour par defaut", example = "2026-12-05")
        @PastOrPresent LocalDate dateRealisation,
        @Schema(example = "Charge augmentee a 60 kg") @Size(max = 500) String commentaire
) {
}
