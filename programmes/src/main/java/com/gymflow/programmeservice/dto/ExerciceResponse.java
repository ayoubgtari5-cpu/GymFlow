package com.gymflow.programmeservice.dto;

import com.gymflow.programmeservice.entity.EtatEquipement;
import com.gymflow.programmeservice.entity.Niveau;

public record ExerciceResponse(
        Long id,
        String nom,
        String muscleCible,
        Niveau niveau,
        Integer series,
        Integer repetitions,
        Integer tempsReposSecondes,
        String mediaUrl,
        Long equipementId,
        EtatEquipement etatEquipement
) {
}
