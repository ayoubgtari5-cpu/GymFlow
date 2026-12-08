package com.gymflow.performanceservice.dto;

import java.time.LocalDate;

public record MesureResponse(
        String id,
        Long membreId,
        LocalDate date,
        Double poids,
        Double taille,
        Double tourDeTaille,
        Double imc,
        String commentaireCoach
) {
}
