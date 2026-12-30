package com.jobboard.nutrition.dto;

import com.jobboard.nutrition.entity.TypeRepas;

import java.math.BigDecimal;

public record RepasResponse(
        Long id,
        Long planId,
        TypeRepas type,
        String description,
        Integer calories,
        BigDecimal proteines
) {
}
