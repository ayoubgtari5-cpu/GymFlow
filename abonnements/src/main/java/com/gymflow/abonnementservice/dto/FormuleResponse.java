package com.gymflow.abonnementservice.dto;

import java.math.BigDecimal;

public record FormuleResponse(
        Long id,
        String nom,
        String description,
        BigDecimal prix,
        Integer dureeMois,
        boolean accesCoursCollectifs,
        boolean active
) {
}
