package com.gymflow.performanceservice.dto;

import com.gymflow.performanceservice.document.StatutObjectif;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nouveau statut d'un objectif EN_COURS : ABANDONNE ou ATTEINT")
public record StatutRequest(
        @Schema(example = "ABANDONNE") @NotNull(message = "statut is required") StatutObjectif statut
) {
}
