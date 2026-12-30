package com.gymflow.programmeservice.dto;

import com.gymflow.programmeservice.entity.Niveau;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Donnees pour creer ou modifier un exercice")
public record ExerciceRequest(
        @Schema(example = "Developpe couche") @NotBlank(message = "nom is required") @Size(max = 100) String nom,
        @Schema(example = "pectoraux") @NotBlank(message = "muscleCible is required") @Size(max = 50) String muscleCible,
        @Schema(example = "DEBUTANT") @NotNull(message = "niveau is required") Niveau niveau,
        @Schema(example = "4") @NotNull @Min(1) @Max(20) Integer series,
        @Schema(example = "10") @NotNull @Min(1) @Max(100) Integer repetitions,
        @Schema(example = "90") @NotNull @Min(0) @Max(600) Integer tempsReposSecondes,
        @Schema(example = "https://exemple.com/developpe-couche.mp4") @Size(max = 500) String mediaUrl,
        @Schema(description = "Id de l'equipement dans le service Equipements (optionnel)", example = "1")
        @Positive Long equipementId
) {
}
