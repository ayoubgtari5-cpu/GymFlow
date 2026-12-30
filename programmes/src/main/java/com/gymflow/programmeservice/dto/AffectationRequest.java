package com.gymflow.programmeservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Affectation d'un programme a un membre par son coach")
public record AffectationRequest(
        @Schema(example = "1") @NotNull(message = "membreId is required") @Positive Long membreId,
        @Schema(description = "Coach qui fait l'affectation (lu dans le JWT plus tard) : doit etre l'auteur du programme",
                example = "10")
        @NotNull(message = "coachId is required") @Positive Long coachId
) {
}
