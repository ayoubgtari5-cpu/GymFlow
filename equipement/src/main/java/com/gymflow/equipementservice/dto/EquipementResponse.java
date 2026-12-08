package com.gymflow.equipementservice.dto;

import com.gymflow.equipementservice.entity.EtatEquipement;

public record EquipementResponse(
        Long id,
        String nom,
        String categorie,
        String marque,
        Integer quantite,
        String photoUrl,
        EtatEquipement etat,
        long maintenancesOuvertes
) {
}
