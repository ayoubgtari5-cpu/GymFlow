package com.jobboard.nutrition.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PlanRequest(
        @NotBlank @Size(max = 120) String titre,
        @NotBlank @Size(max = 500) String objectif,
        @NotNull @Min(1) Integer caloriesParJour,
        @NotNull @Min(1) Integer duree
) {
}
