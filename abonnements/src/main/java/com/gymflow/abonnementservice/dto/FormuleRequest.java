package com.gymflow.abonnementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Schema(description = "Donnees pour creer ou modifier une formule")
public record FormuleRequest(
        @Schema(example = "Premium") @NotBlank(message = "le nom est obligatoire") @Size(max = 100) String nom,
        @Schema(example = "Acces illimite a la salle et aux cours collectifs") @Size(max = 500) String description,
        @Schema(example = "89.90") @NotNull(message = "le prix est obligatoire")
        @DecimalMin(value = "0.0", message = "le prix doit etre positif") @Digits(integer = 8, fraction = 2) BigDecimal prix,
        @Schema(example = "1") @NotNull(message = "la duree est obligatoire")
        @Min(value = 1, message = "la duree minimale est 1 mois") @Max(value = 36, message = "la duree maximale est 36 mois") Integer dureeMois,
        @Schema(example = "true") @NotNull(message = "accesCoursCollectifs est obligatoire") Boolean accesCoursCollectifs,
        @Schema(description = "true par defaut", example = "true") Boolean active
) {
}
