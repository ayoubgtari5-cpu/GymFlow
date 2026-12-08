package com.gymflow.equipementservice.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Donnees pour ajouter ou modifier un equipement (l'etat est gere par les maintenances)")
public record EquipementRequest(
        @Schema(example = "Tapis de course") @NotBlank(message = "nom is required") @Size(max = 100) String nom,
        @Schema(example = "cardio") @NotBlank(message = "categorie is required") @Size(max = 50) String categorie,
        @Schema(example = "Technogym") @Size(max = 100) String marque,
        @Schema(example = "3") @NotNull(message = "quantite is required") @Min(0) @Max(1000) Integer quantite,
        @Schema(example = "https://exemple.com/tapis.jpg") @Size(max = 500) String photoUrl
) {
}
