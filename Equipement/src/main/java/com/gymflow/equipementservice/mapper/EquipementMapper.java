package com.gymflow.equipementservice.mapper;

import com.gymflow.equipementservice.dto.EquipementRequest;
import com.gymflow.equipementservice.dto.EquipementResponse;
import com.gymflow.equipementservice.dto.MaintenanceResponse;
import com.gymflow.equipementservice.entity.Equipement;
import com.gymflow.equipementservice.entity.Maintenance;
import com.gymflow.equipementservice.entity.StatutMaintenance;

/** Conversions entite <-> DTO. */
public final class EquipementMapper {

    private EquipementMapper() {
    }

    public static Equipement toEntity(EquipementRequest r) {
        Equipement e = new Equipement();
        updateEntity(e, r);
        return e;
    }

    public static void updateEntity(Equipement e, EquipementRequest r) {
        e.setNom(r.nom().trim());
        e.setCategorie(r.categorie().trim().toLowerCase());
        e.setMarque(r.marque());
        e.setQuantite(r.quantite());
        e.setPhotoUrl(r.photoUrl());
    }

    public static EquipementResponse toResponse(Equipement e) {
        long ouvertes = e.getMaintenances().stream()
                .filter(m -> m.getStatut() != StatutMaintenance.TERMINEE)
                .count();
        return new EquipementResponse(e.getId(), e.getNom(), e.getCategorie(), e.getMarque(),
                e.getQuantite(), e.getPhotoUrl(), e.getEtat(), ouvertes);
    }

    public static MaintenanceResponse toResponse(Maintenance m) {
        Equipement e = m.getEquipement();
        return new MaintenanceResponse(m.getId(), e.getId(), e.getNom(), e.getEtat(),
                m.getDescriptionPanne(), m.getDateSignalement(), m.getDateReparation(),
                m.getStatut(), m.getSignaleParId());
    }
}
