package com.gymflow.programmeservice.client;

/** Vue de l'equipement renvoyee par equipement-service (seuls les champs utiles). */
public record EquipementDto(Long id, String nom, String etat) {

    public boolean enService() {
        return "EN_SERVICE".equals(etat);
    }
}
