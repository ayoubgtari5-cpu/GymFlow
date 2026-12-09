package com.jobboard.nutrition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AffectationMembreRequest(
        @NotBlank @Size(max = 100) String membreId
) {
}
