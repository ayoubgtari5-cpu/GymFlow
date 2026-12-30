package com.gymflow.coursservice.abonnement;

import java.time.LocalDate;

/** Abonnement renvoye par abonnement-service (seuls les champs utiles a Cours). */
public record AbonnementDto(Long id, String membreId, String formuleNom, boolean accesCoursCollectifs,
                            LocalDate dateDebut, LocalDate dateFin, String statut, long joursRestants) {
}
