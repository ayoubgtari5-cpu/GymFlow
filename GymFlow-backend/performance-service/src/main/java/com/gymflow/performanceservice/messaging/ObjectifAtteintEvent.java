package com.gymflow.performanceservice.messaging;

import java.time.LocalDate;

/**
 * Message "objectif.atteint" envoye a Nutrition.
 * membreId est envoye en texte : c'est le format attendu par les autres services.
 */
public record ObjectifAtteintEvent(String membreId, String objectifId, String objectif, String type,
                                   Double valeurCible, LocalDate dateAtteinte) {
}
