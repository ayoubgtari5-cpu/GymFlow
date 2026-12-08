package com.gymflow.performanceservice.dto;

import com.gymflow.performanceservice.document.StatutObjectif;
import com.gymflow.performanceservice.document.TypeObjectif;

import java.time.LocalDate;

public record ObjectifResponse(
        String id,
        Long membreId,
        String titre,
        TypeObjectif type,
        Double valeurInitiale,
        Double valeurCible,
        Double valeurActuelle,
        double pourcentageAtteinte,
        LocalDate dateLimite,
        LocalDate dateCreation,
        StatutObjectif statut
) {
}
