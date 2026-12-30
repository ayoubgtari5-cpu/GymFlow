package com.jobboard.nutrition.dto;

/**
 * Objectif renvoye par le microservice Performances (GET /api/objectifs?membreId=).
 * Seuls les champs utiles a Nutrition sont lus ; les autres sont ignores.
 */
public record ObjectifPerformance(String id, String titre, String type, Double valeurCible, String statut) {
}
