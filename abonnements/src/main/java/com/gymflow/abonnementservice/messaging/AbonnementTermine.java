package com.gymflow.abonnementservice.messaging;

import java.time.Instant;

/**
 * Fin d'un abonnement (expiration ou resiliation).
 * Le corps JSON envoye a RabbitMQ est {"membreId": "...", "survenuLe": "2026-12-08T10:00:00Z"} :
 * c'est le format lu par le microservice Cours.
 */
public record AbonnementTermine(TypeEvenement type, String membreId, Instant survenuLe) {

    /** Corps du message, sans le type (porte par la cle de routage). */
    public record Message(String membreId, Instant survenuLe) {
    }

    public Message message() {
        return new Message(membreId, survenuLe);
    }
}
