package com.gymflow.programmeservice.dto;

import com.gymflow.programmeservice.entity.Niveau;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.List;

@Schema(description = "Donnees pour creer ou modifier un programme")
public record ProgrammeRequest(
        @Schema(example = "Prise de masse 8 semaines") @NotBlank(message = "titre is required") @Size(max = 100) String titre,
        @Schema(example = "prise de masse") @NotBlank(message = "objectif is required") @Size(max = 100) String objectif,
        @Schema(example = "INTERMEDIAIRE") @NotNull(message = "niveau is required") Niveau niveau,
        @Schema(example = "8") @NotNull @Min(1) @Max(52) Integer dureeSemaines,
        @Schema(description = "Coach auteur (lu dans le JWT plus tard)", example = "10")
        @NotNull(message = "coachId is required") @Positive Long coachId,
        @Schema(description = "Membre affecte (optionnel)", example = "1") @Positive Long membreId,
        @Schema(description = "Ids des exercices du programme (optionnel)", example = "[1, 2]")
        List<@NotNull @Positive Long> exerciceIds
) {
}
