package com.gymflow.abonnementservice.dto;

import com.gymflow.abonnementservice.entity.StatutAbonnement;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Nouveau statut : SUSPENDU, ACTIF (reprise) ou RESILIE")
public record StatutRequest(
        @Schema(example = "SUSPENDU") @NotNull(message = "le statut est obligatoire") StatutAbonnement statut
) {
}
