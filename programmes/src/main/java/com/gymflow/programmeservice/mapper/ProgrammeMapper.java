package com.gymflow.programmeservice.mapper;

import com.gymflow.programmeservice.dto.*;
import com.gymflow.programmeservice.entity.Exercice;
import com.gymflow.programmeservice.entity.Programme;
import com.gymflow.programmeservice.entity.Seance;

import java.util.Comparator;

/** Conversions entite <-> DTO. */
public final class ProgrammeMapper {

    private ProgrammeMapper() {
    }

    public static Exercice toEntity(ExerciceRequest r) {
        Exercice e = new Exercice();
        updateEntity(e, r);
        return e;
    }

    public static void updateEntity(Exercice e, ExerciceRequest r) {
        e.setNom(r.nom().trim());
        e.setMuscleCible(r.muscleCible().trim().toLowerCase());
        e.setNiveau(r.niveau());
        e.setSeries(r.series());
        e.setRepetitions(r.repetitions());
        e.setTempsReposSecondes(r.tempsReposSecondes());
        e.setMediaUrl(r.mediaUrl());
        e.setEquipementId(r.equipementId());
    }

    public static ExerciceResponse toResponse(Exercice e) {
        return new ExerciceResponse(e.getId(), e.getNom(), e.getMuscleCible(), e.getNiveau(),
                e.getSeries(), e.getRepetitions(), e.getTempsReposSecondes(), e.getMediaUrl(),
                e.getEquipementId(), e.getEtatEquipement());
    }

    /** Champs simples du programme (les exercices sont geres par le service). */
    public static void updateEntity(Programme p, ProgrammeRequest r) {
        p.setTitre(r.titre().trim());
        p.setObjectif(r.objectif().trim());
        p.setNiveau(r.niveau());
        p.setDureeSemaines(r.dureeSemaines());
        p.setCoachId(r.coachId());
        p.setMembreId(r.membreId());
    }

    public static ProgrammeResponse toResponse(Programme p) {
        return new ProgrammeResponse(p.getId(), p.getTitre(), p.getObjectif(), p.getNiveau(),
                p.getDureeSemaines(), p.getCoachId(), p.getMembreId(),
                p.getExercices().stream()
                        .sorted(Comparator.comparing(Exercice::getId))
                        .map(ProgrammeMapper::toResponse)
                        .toList());
    }

    public static SeanceResponse toResponse(Seance s) {
        return new SeanceResponse(s.getId(), s.getProgramme().getId(), s.getExercice().getId(),
                s.getExercice().getNom(), s.getSemaine(), s.getDateRealisation(), s.getCommentaire());
    }
}
