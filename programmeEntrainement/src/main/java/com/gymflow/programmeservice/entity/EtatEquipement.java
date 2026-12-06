package com.gymflow.programmeservice.entity;

/**
 * Etat de l'equipement utilise par un exercice.
 * Mis a jour plus tard par OpenFeign (A_VERIFIER si Equipements est indisponible)
 * et par RabbitMQ (equipement.hors-service / equipement.repare).
 */
public enum EtatEquipement {
    DISPONIBLE, HORS_SERVICE, A_VERIFIER
}
