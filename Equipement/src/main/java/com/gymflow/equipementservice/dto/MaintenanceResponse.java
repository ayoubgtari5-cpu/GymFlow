package com.gymflow.equipementservice.dto;

import com.gymflow.equipementservice.entity.EtatEquipement;
import com.gymflow.equipementservice.entity.StatutMaintenance;

import java.time.LocalDate;

public record MaintenanceResponse(
        Long id,
        Long equipementId,
        String equipementNom,
        EtatEquipement etatEquipement,
        String descriptionPanne,
        LocalDate dateSignalement,
        LocalDate dateReparation,
        StatutMaintenance statut,
        Long signaleParId
) {
}
