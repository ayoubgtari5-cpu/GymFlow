package com.gymflow.programmeservice.dto;

import com.gymflow.programmeservice.entity.Niveau;

import java.util.List;

public record ProgrammeResponse(
        Long id,
        String titre,
        String objectif,
        Niveau niveau,
        Integer dureeSemaines,
        Long coachId,
        Long membreId,
        List<ExerciceResponse> exercices
) {
}
