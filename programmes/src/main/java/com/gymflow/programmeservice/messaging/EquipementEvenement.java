package com.gymflow.programmeservice.messaging;

import java.time.Instant;

/** Corps du message publie par equipement-service. */
public record EquipementEvenement(Long equipementId, String nom, String etat, Instant survenuLe) {
}
