package com.gymflow.equipementservice.dto;

import com.gymflow.equipementservice.entity.StatutMaintenance;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nouveau statut : EN_COURS (reparation commencee) ou TERMINEE (reparee)")
public record StatutRequest(
        @Schema(example = "TERMINEE") @NotNull(message = "statut is required") StatutMaintenance statut
) {
}
