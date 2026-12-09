package com.gymflow.equipementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

@Schema(description = "Modifier une maintenance (le statut se change avec PATCH /api/maintenances/{id}/statut)")
public record MaintenanceUpdateRequest(
        @Schema(example = "Courroie usee, piece commandee") @NotBlank(message = "descriptionPanne is required")
        @Size(max = 500) String descriptionPanne,
        @Schema(example = "2026-12-08") @PastOrPresent LocalDate dateSignalement
) {
}
