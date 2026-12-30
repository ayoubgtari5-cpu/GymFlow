package com.gymflow.performanceservice.dto;

import com.gymflow.performanceservice.document.TypeObjectif;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Creer ou modifier un objectif")
public record ObjectifRequest(
        @Schema(example = "1") @NotNull(message = "membreId is required") @Positive Long membreId,
        @Schema(example = "Perdre 5 kg") @NotBlank(message = "titre is required") @Size(max = 100) String titre,
        @Schema(example = "POIDS") @NotNull(message = "type is required") TypeObjectif type,
        @Schema(example = "85") @NotNull(message = "valeurCible is required") @Positive Double valeurCible,
        @Schema(example = "2027-03-01") @NotNull(message = "dateLimite is required") @FutureOrPresent LocalDate dateLimite,
        @Schema(description = "Optionnelle : sinon prise sur la derniere mesure du membre", example = "88")
        @Positive Double valeurInitiale
) {
}
