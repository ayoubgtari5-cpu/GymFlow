package com.jobboard.nutrition.dto;

import java.math.BigDecimal;

public record TotauxResponse(
        Long planId,
        long caloriesTotales,
        BigDecimal proteinesTotales,
        int cibleCalories,
        long ecartCalories,
        boolean objectifCaloriqueAtteint
) {
}
