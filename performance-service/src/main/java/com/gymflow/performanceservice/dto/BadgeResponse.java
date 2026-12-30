package com.gymflow.performanceservice.dto;

public record BadgeResponse(
        String code,
        String nom,
        String description,
        boolean obtenu
) {
}
