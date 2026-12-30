package com.gymflow.coursservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InscriptionRequest(@NotNull @Positive Long coursId, @NotBlank @Size(max = 100) String membreId) {
}
