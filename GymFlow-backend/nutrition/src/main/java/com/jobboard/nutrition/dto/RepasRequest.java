package com.jobboard.nutrition.dto;

import com.jobboard.nutrition.entity.TypeRepas;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record RepasRequest(
        @NotNull @Min(1) Long planId,
        @NotNull TypeRepas type,
        @NotBlank @Size(max = 1000) String description,
        @NotNull @Min(0) Integer calories,
        @NotNull @DecimalMin("0.0") @Digits(integer = 6, fraction = 2) BigDecimal proteines
) {
}
