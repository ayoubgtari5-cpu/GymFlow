package com.gymflow.programmeservice.dto;

import java.util.List;

/** Avancement d'un programme : seances cochees / seances prevues (duree x nombre d'exercices). */
public record AvancementResponse(
        Long programmeId,
        long seancesPrevues,
        long seancesRealisees,
        double pourcentage,
        List<SemaineAvancement> semaines
) {
    public record SemaineAvancement(int semaine, long realisees, long prevues) {
    }
}
