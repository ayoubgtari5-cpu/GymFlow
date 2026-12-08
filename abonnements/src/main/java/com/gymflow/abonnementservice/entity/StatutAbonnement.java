package com.gymflow.abonnementservice.entity;

/**
 * Cycle de vie d'un abonnement.
 * ACTIF <-> SUSPENDU ; ACTIF ou SUSPENDU -> RESILIE ; ACTIF -> EXPIRE (tache planifiee uniquement).
 */
public enum StatutAbonnement {
    ACTIF,
    SUSPENDU,
    RESILIE,
    EXPIRE;

    /** Un abonnement "en cours" bloque toute nouvelle souscription du meme membre. */
    public boolean estEnCours() {
        return this == ACTIF || this == SUSPENDU;
    }
}
