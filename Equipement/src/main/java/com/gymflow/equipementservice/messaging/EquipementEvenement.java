package com.gymflow.equipementservice.messaging;

import java.time.Instant;

/**
 * Evenement publie sur RabbitMQ quand un equipement change d'etat.
 * cleRoutage : "equipement.hors-service" ou "equipement.repare".
 */
public record EquipementEvenement(String cleRoutage, Long equipementId, String nom, String etat, Instant survenuLe) {

    public static final String HORS_SERVICE = "equipement.hors-service";
    public static final String REPARE = "equipement.repare";

    /** Corps JSON envoye aux consommateurs (sans la cle de routage, deja dans l'enveloppe AMQP). */
    public record Message(Long equipementId, String nom, String etat, Instant survenuLe) {
    }

    public Message message() {
        return new Message(equipementId, nom, etat, survenuLe);
    }
}
