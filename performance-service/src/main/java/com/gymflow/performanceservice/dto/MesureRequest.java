package com.gymflow.performanceservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Schema(description = "Ajouter ou modifier une mesure : l'IMC est calcule par le service")
public record MesureRequest(
        @Schema(example = "1") @NotNull(message = "membreId is required") @Positive Long membreId,
        @Schema(description = "Facultative : date du jour par defaut", example = "2026-12-08")
        @PastOrPresent LocalDate date,
        @Schema(description = "Poids en kg", example = "88")
        @NotNull(message = "poids is required") @DecimalMin("20") @DecimalMax("300") Double poids,
        @Schema(description = "Taille en cm", example = "180")
        @NotNull(message = "taille is required") @DecimalMin("100") @DecimalMax("250") Double taille,
        @Schema(description = "Tour de taille en cm (optionnel)", example = "92")
        @DecimalMin("30") @DecimalMax("200") Double tourDeTaille,
        @Schema(example = "Bonne progression, garder le rythme") @Size(max = 500) String commentaireCoach
) {
}
