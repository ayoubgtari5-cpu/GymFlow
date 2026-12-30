package com.gymflow.abonnementservice.messaging;

/** Evenements publies sur l'echange gymflow.abonnements ; la cle de routage est ecoutee par Cours. */
public enum TypeEvenement {
    EXPIRE("abonnement.expire"),
    RESILIE("abonnement.resilie");

    private final String cleRoutage;

    TypeEvenement(String cleRoutage) {
        this.cleRoutage = cleRoutage;
    }

    public String cleRoutage() {
        return cleRoutage;
    }
}
