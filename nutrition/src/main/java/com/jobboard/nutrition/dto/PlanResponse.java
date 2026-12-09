package com.jobboard.nutrition.dto;

public record PlanResponse(
        Long id,
        String titre,
        String objectif,
        Integer caloriesParJour,
        Integer duree,
        String coachId,
        String membreId
) {
}
