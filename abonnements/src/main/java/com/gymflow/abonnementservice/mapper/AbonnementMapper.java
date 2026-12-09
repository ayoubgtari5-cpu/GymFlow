package com.gymflow.abonnementservice.mapper;

import com.gymflow.abonnementservice.dto.AbonnementResponse;
import com.gymflow.abonnementservice.dto.FormuleRequest;
import com.gymflow.abonnementservice.dto.FormuleResponse;
import com.gymflow.abonnementservice.entity.Abonnement;
import com.gymflow.abonnementservice.entity.Formule;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Conversions entite <-> DTO. */
public final class AbonnementMapper {

    private AbonnementMapper() {
    }

    public static void updateEntity(Formule f, FormuleRequest r) {
        f.setNom(r.nom().trim());
        f.setDescription(r.description());
        f.setPrix(r.prix());
        f.setDureeMois(r.dureeMois());
        f.setAccesCoursCollectifs(r.accesCoursCollectifs());
        f.setActive(r.active() == null || r.active());
    }

    public static FormuleResponse toResponse(Formule f) {
        return new FormuleResponse(f.getId(), f.getNom(), f.getDescription(), f.getPrix(),
                f.getDureeMois(), f.isAccesCoursCollectifs(), f.isActive());
    }

    /** joursRestants : jours jusqu'a la fin incluse pour un abonnement en cours, 0 sinon. */
    public static AbonnementResponse toResponse(Abonnement a, LocalDate aujourdhui) {
        Formule f = a.getFormule();
        long joursRestants = a.getStatut().estEnCours()
                ? Math.max(0, ChronoUnit.DAYS.between(aujourdhui, a.getDateFin()) + 1)
                : 0;
        return new AbonnementResponse(a.getId(), a.getMembreId(), a.getMembreEmail(), f.getId(), f.getNom(),
                f.isAccesCoursCollectifs(), a.getDateDebut(), a.getDateFin(), a.getStatut(),
                a.isRenouvellementAutomatique(), joursRestants);
    }
}
