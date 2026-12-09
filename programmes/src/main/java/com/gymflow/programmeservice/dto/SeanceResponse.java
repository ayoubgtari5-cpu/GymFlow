package com.gymflow.programmeservice.dto;

import java.time.LocalDate;

public record SeanceResponse(
        Long id,
        Long programmeId,
        Long exerciceId,
        String exerciceNom,
        Integer semaine,
        LocalDate dateRealisation,
        String commentaire
) {
}
