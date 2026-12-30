package com.gymflow.abonnementservice.dto;

import com.gymflow.abonnementservice.entity.StatutAbonnement;

import java.time.LocalDate;

public record AbonnementResponse(
        Long id,
        String membreId,
        String membreEmail,
        Long formuleId,
        String formuleNom,
        boolean accesCoursCollectifs,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutAbonnement statut,
        boolean renouvellementAutomatique,
        long joursRestants
) {
}
